package orbit.app.log;

import java.awt.Color;

/** What a log line is about, for the log's filters and its coloured tags. */
public enum LogCategory {
    WORK("Work", 0x60a5fa),
    SUMMARY("Totals", 0xa78bfa),
    BATTLE("Combat", 0xf87171),
    /** What the game paid: experience, honor, credits, uridium, items (per kill and summed up). */
    REWARDS("Loot", 0xeab308),
    /** Boxes and ores picked up. */
    LOOT("Collecting", 0xfbbf24),
    TRADE("Trade", 0x34d399),
    SAFETY("Safety", 0xfb923c),
    MOVE("Flights", 0x38bdf8),
    QUESTS("Quests", 0xe879f9),
    PET("PET", 0xf472b6),
    GROUP("Group", 0x2dd4bf),
    SHIP("Ship", 0xa3e635),
    CONNECTION("Connection", 0x94a3b8),
    OTHER("Other", 0x9ca3af);

    private final String label;
    private final Color color;

    LogCategory(String label, int rgb) {
        this.label = label;
        this.color = new Color(rgb);
    }

    /** In the window's language (docs/I18N.md). */
    public String label() {
        return orbit.world.I18n.t(label);
    }

    public Color color() {
        return color;
    }
}
