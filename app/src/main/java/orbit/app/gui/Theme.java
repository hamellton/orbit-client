package orbit.app.gui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Insets;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import javax.swing.UIManager;

/**
 * One palette for every window (the bot window, the configs): surfaces a step apart, soft borders, one accent — dark
 * (deep blue-grey, the program's look) or light (the old iBot's silver and white, made modern), the user's choice
 * (2026-12-05, docs/DECK.md «Темы»), switched without a restart. Based on FlatLaf Dark or Light with its theme
 * variables replaced.
 *
 * <p>The map and what is drawn on it keep their look in both themes ({@link Dark}): the game's pictures are dark and the
 * map is frozen (docs/PLAN.md).
 */
public final class Theme {

    public enum Mode {
        DARK, LIGHT
    }

    /** The window. */
    public static Color BACKGROUND;
    /** Headers, bars, side lists. */
    public static Color SURFACE;
    /** Fields, lists, tables. */
    public static Color FIELD;
    /** Buttons. */
    public static Color BUTTON;
    public static Color BORDER;
    public static Color TEXT;
    public static Color DIM;
    public static Color ACCENT;
    public static Color SELECTION;
    /**
     * Borders of fields, buttons, lists and menus: in the dark theme a step brighter than {@link #BORDER} — Windows draws
     * no shadow round menus and fields, and they ran into the ground there (seen live 2026-12-05 on the test machine).
     */
    public static Color CONTROL_BORDER;
    /** A menu's ground: in the dark theme a step lighter than the fields and tables it opens over. */
    public static Color MENU;

    /** The dark theme's colours for good: the map, its overlays and the side cards' own drawing. */
    public static final class Dark {
        public static final Color BACKGROUND = new Color(0x0f141c);
        public static final Color SURFACE = new Color(0x131923);
        public static final Color FIELD = new Color(0x18202b);
        public static final Color BUTTON = new Color(0x1d2633);
        public static final Color BORDER = new Color(0x263041);
        public static final Color TEXT = new Color(0xdfe6ee);
        public static final Color DIM = new Color(0x8b96a8);
        public static final Color ACCENT = new Color(0x5a9fd6);
        public static final Color SELECTION = new Color(0x1e3a54);

        private Dark() {
        }
    }

    private static Mode mode = Mode.DARK;

    static {
        colors(Mode.DARK);
    }

    private static boolean done;

    private Theme() {
    }

    public static Mode mode() {
        return mode;
    }

    public static boolean light() {
        return mode == Mode.LIGHT;
    }

    private static void colors(Mode m) {
        if (m == Mode.LIGHT) {
            BACKGROUND = new Color(0xe8ecf1);
            SURFACE = new Color(0xdde3ea);
            FIELD = new Color(0xffffff);
            BUTTON = new Color(0xf6f8fb);
            BORDER = new Color(0xb4bfcc);
            TEXT = new Color(0x1c2632);
            DIM = new Color(0x5a6878);
            ACCENT = new Color(0x2f6fbf);
            SELECTION = new Color(0xcfe0f6);
            CONTROL_BORDER = BORDER;
            MENU = FIELD;
        } else {
            BACKGROUND = Dark.BACKGROUND;
            SURFACE = Dark.SURFACE;
            FIELD = Dark.FIELD;
            BUTTON = Dark.BUTTON;
            BORDER = Dark.BORDER;
            TEXT = Dark.TEXT;
            DIM = Dark.DIM;
            ACCENT = Dark.ACCENT;
            SELECTION = Dark.SELECTION;
            CONTROL_BORDER = new Color(0x3a4659);
            MENU = new Color(0x222c3b);
        }
    }

    /** Text for a label or a dialog that wraps at about {@code widthPx} instead of stretching the window. */
    public static String wrapped(String text, int widthPx) {
        String safe = String.valueOf(text).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><div style='width:" + widthPx + "px'>" + safe + "</div></html>";
    }

    /** Once per program, before the first window: the theme chosen last on this machine. */
    public static synchronized void setup() {
        if (done) {
            return;
        }
        done = true;
        mode = read(FILE);
        colors(mode);
        install();
        AppIcon.install(); // the iBot icon on every window, in the Dock and on the taskbar
    }

    /**
     * Another theme from now on, kept for the next start. The look and feel is set anew and every window's parts take
     * it; a window that coloured its parts itself is to be built again (the manager does it, as for a new language).
     */
    public static synchronized void switchTo(Mode m) {
        mode = m;
        write(FILE, m);
        colors(m);
        install();
        FlatLaf.updateUI();
    }

    private static void install() {
        boolean light = mode == Mode.LIGHT;
        // macOS draws the title bar itself: one to match
        System.setProperty("apple.awt.application.appearance", light ? "NSAppearanceNameAqua" : "NSAppearanceNameDarkAqua");
        FlatLaf.setGlobalExtraDefaults(Map.ofEntries(
                Map.entry("@background", hex(BACKGROUND)),
                Map.entry("@foreground", hex(TEXT)),
                Map.entry("@componentBackground", hex(FIELD)),
                Map.entry("@buttonBackground", hex(BUTTON)),
                Map.entry("@menuBackground", hex(MENU)),
                Map.entry("@accentColor", hex(ACCENT)),
                Map.entry("@accentBaseColor", hex(ACCENT)),
                Map.entry("@selectionBackground", hex(SELECTION)),
                Map.entry("@selectionForeground", hex(TEXT)),
                Map.entry("@disabledForeground", hex(DIM))));
        if (light) {
            FlatLightLaf.setup();
        } else {
            FlatDarkLaf.setup();
        }
        orbit.app.I18n.swingTexts(); // Yes, No, OK, Cancel in the window's language
        UIManager.put("Component.arc", 6);
        UIManager.put("Button.arc", 6);
        UIManager.put("TextComponent.arc", 5);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.borderColor", CONTROL_BORDER);
        UIManager.put("Component.disabledBorderColor", BORDER);
        UIManager.put("Button.borderColor", CONTROL_BORDER);
        UIManager.put("PopupMenu.borderColor", CONTROL_BORDER);
        UIManager.put("PopupMenu.background", MENU);
        UIManager.put("ComboBox.popupBackground", MENU);
        UIManager.put("Button.hoverBackground", light ? new Color(0xe6edf6) : new Color(0x243042));
        UIManager.put("Button.pressedBackground", light ? new Color(0xd5e3f5) : new Color(0x2b384c));
        UIManager.put("Button.default.background", light ? ACCENT : new Color(0x24496b));
        UIManager.put("Button.default.foreground", light ? Color.WHITE : TEXT);
        if (light) {
            // the default button stays the accent with white words when it has the focus too (it went light with white
            // words in the stop dialog, seen live 2026-12-05)
            UIManager.put("Button.default.focusedBackground", ACCENT);
            UIManager.put("Button.default.hoverBackground", new Color(0x2a63ab));
            UIManager.put("Button.default.pressedBackground", new Color(0x24589a));
            UIManager.put("Button.default.borderColor", new Color(0x2a63ab));
            UIManager.put("Button.default.focusedBorderColor", new Color(0x1d4f8f));
        }
        UIManager.put("Separator.foreground", BORDER);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        // scroll bars easy to see and to catch: wider, a clearer thumb, brighter under the mouse
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("ScrollBar.thumb", light ? new Color(0xb8c2ce) : new Color(0x354153));
        UIManager.put("ScrollBar.hoverThumbColor", light ? new Color(0x98a4b3) : new Color(0x4a5a72));
        UIManager.put("ScrollBar.pressedThumbColor", light ? new Color(0x7f8c9c) : new Color(0x5a6c88));
        UIManager.put("ScrollBar.hoverTrackColor", light ? new Color(0xdde3ea) : new Color(0x151b25));
        UIManager.put("ScrollBar.minimumThumbSize", new java.awt.Dimension(12, 36));
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("TabbedPane.tabHeight", 34);
        UIManager.put("TabbedPane.background", SURFACE);
        UIManager.put("TabbedPane.selectedBackground", BACKGROUND);
        UIManager.put("TabbedPane.selectedForeground", TEXT);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.hoverColor", light ? new Color(0xe6edf6) : new Color(0x1a2230));
        UIManager.put("TabbedPane.focusColor", BACKGROUND);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.inactiveUnderlineColor", light ? ACCENT : DIM);
        UIManager.put("TabbedPane.contentAreaColor", BORDER);
        UIManager.put("TabbedPane.tabSeparatorsFullHeight", true);
        // tabs in rows keep their order: the chosen tab's row is not moved down to the content (it jumbled Deck's
        // tabs in the narrow iBot window, seen live 2026-12-05); only windows with tabs in rows are touched
        UIManager.put("TabbedPane.rotateTabRuns", false);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("SplitPane.background", BACKGROUND);
        // the divider: a visible grip and arrows big enough to hit
        UIManager.put("SplitPaneDivider.gripColor", light ? new Color(0x8f9bab) : new Color(0x5a6c88));
        UIManager.put("SplitPaneDivider.gripDotCount", 5);
        UIManager.put("SplitPane.dividerSize", 10);
        UIManager.put("SplitPaneDivider.oneTouchArrowColor", DIM);
        UIManager.put("SplitPaneDivider.oneTouchHoverArrowColor", TEXT);
        UIManager.put("SplitPaneDivider.oneTouchPressedArrowColor", ACCENT);
        UIManager.put("SplitPaneDivider.oneTouchButtonSize", 8);
        UIManager.put("SplitPaneDivider.oneTouchButtonOffset", 6);
        UIManager.put("List.background", FIELD);
        UIManager.put("Table.background", FIELD);
        UIManager.put("Table.gridColor", light ? new Color(0xd3dae3) : BORDER);
        UIManager.put("TableHeader.background", SURFACE);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
        UIManager.put("ToolTip.background", light ? new Color(0xfdfdfe) : SURFACE);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createLineBorder(BORDER));
        UIManager.put("TitlePane.background", SURFACE);
        UIManager.put("Label.disabledForeground", DIM);
    }

    /** {@code local/ui-view.properties} (beside the manager's look); another file with {@code -Dorbit.view.file=…}. */
    static final Path FILE = Path.of(System.getProperty("orbit.view.file", "local/ui-view.properties"));

    static Mode read(Path file) {
        Properties p = new Properties();
        if (Files.isRegularFile(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                p.load(r);
            } catch (IOException e) {
                return Mode.DARK;
            }
        }
        return "light".equalsIgnoreCase(p.getProperty("theme", "dark").strip()) ? Mode.LIGHT : Mode.DARK;
    }

    static void write(Path file, Mode m) {
        Properties p = new Properties();
        try {
            if (Files.isRegularFile(file)) {
                try (Reader r = Files.newBufferedReader(file)) {
                    p.load(r);
                }
            }
            p.setProperty("theme", m == Mode.LIGHT ? "light" : "dark");
            p.remove("deckTheme"); // the one theme of every window now
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "The account manager's look (radar or deck) and the windows' theme (dark or light)");
            }
        } catch (IOException e) {
            org.slf4j.LoggerFactory.getLogger(Theme.class).warn("Theme choice not saved: {}", e.getMessage());
        }
    }

    public static String hex(Color c) {
        return String.format("#%06x", c.getRGB() & 0xffffff);
    }
}
