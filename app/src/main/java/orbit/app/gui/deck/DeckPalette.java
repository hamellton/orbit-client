package orbit.app.gui.deck;

import java.awt.Color;

/**
 * Deck's colours in two themes (user's choice 2026-12-05, docs/DECK.md): light — the old iBot's (silver panels, white
 * tables, strong green and blue bars) made modern — and dark — the program's own (Theme, the side cards). Radar keeps its
 * look; the map and the program's own account view keep theirs in both.
 */
record DeckPalette(String code, boolean light, Color bg, Color surface, Color field, Color button, Color hover, Color border,
                   Color text, Color dim, Color accent, Color selection, Color defaultButton, Color card, Color cardEdge,
                   Color heading, Color rule, Color headingRow, Color problemRow, Color track, Color hp, Color shield,
                   Color cargo, Color xp, Color bad, Color warn, Color go, Color disabled) {

    static final DeckPalette DARK = new DeckPalette("dark", false,
            new Color(0x0f141c), new Color(0x131923), new Color(0x18202b), new Color(0x1d2633), new Color(0x243042),
            new Color(0x263041), new Color(0xdfe6ee), new Color(0x8b96a8), new Color(0x5a9fd6), new Color(0x1e3a54),
            new Color(0x24496b), new Color(0x171e29), new Color(0x313c4e), new Color(0x97a3b6), new Color(0x3a4659),
            new Color(0x131923), new Color(0x2a1a1d), new Color(0x232a36), new Color(0x3fa864), new Color(0x4f82d1),
            new Color(0x7a63b8), new Color(0x3aa3b8), new Color(0xe0605a), new Color(0xe0a33a), new Color(0x2fa868),
            new Color(0x4a5466));

    /** The old iBot's colours, modern: light silver and white, its green hull, blue shield and yellow cargo bars. */
    static final DeckPalette LIGHT = new DeckPalette("light", true,
            new Color(0xe8ecf1), new Color(0xd9dfe7), new Color(0xffffff), new Color(0xf6f8fb), new Color(0xe6edf6),
            new Color(0xb4bfcc), new Color(0x1c2632), new Color(0x5a6878), new Color(0x2f6fbf), new Color(0xcfe0f6),
            new Color(0x2f6fbf), new Color(0xf7f9fc), new Color(0xb4bfcc), new Color(0x4b5b70), new Color(0xd3dae3),
            new Color(0xe3e9f0), new Color(0xfbe3e0), new Color(0xd2d9e2), new Color(0x2e9e4f), new Color(0x2f6fd0),
            new Color(0xe2b228), new Color(0x2a93ad), new Color(0xc8423a), new Color(0xc98a12), new Color(0x23944a),
            new Color(0xa9b3bf));

    private static volatile DeckPalette current = DARK;

    /** The theme in use (read when drawing, so a change shows on the next repaint and rebuild). */
    static DeckPalette p() {
        return current;
    }

    static void use(DeckPalette p) {
        current = p;
    }

    static DeckPalette of(String code) {
        return "light".equalsIgnoreCase(code == null ? "" : code.strip()) ? LIGHT : DARK;
    }

    /** {@code #rrggbb} for a colour in HTML labels. */
    static String hex(Color c) {
        return String.format("#%06x", c.getRGB() & 0xffffff);
    }

    /** The text colour on {@code c}: dark on light colours, white on dark ones. */
    static Color on(Color c) {
        double l = (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255;
        return l > 0.6 ? new Color(0x1c2632) : Color.WHITE;
    }
}
