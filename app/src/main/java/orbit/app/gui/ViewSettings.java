package orbit.app.gui;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Where each block of the account view goes: beside the map, on the map, or nowhere. One choice for
 * all accounts, kept in {@code local/ui.properties}; the views repaint when it changes.
 */
public final class ViewSettings {

    /** The blocks of the account view, in the order they are stacked. */
    public enum Block {
        STATUS(orbit.app.I18n.t("State")),
        SHIP(orbit.app.I18n.t("Ship")),
        TARGET(orbit.app.I18n.t("Target")),
        ATTACKERS(orbit.app.I18n.t("Attackers")),
        BOOSTERS(orbit.app.I18n.t("Boosters")),
        PET(orbit.app.I18n.t("PET")),
        // the results right under the pet: the cards stand in this order
        STATS(orbit.app.I18n.t("Session totals")),
        GROUP(orbit.app.I18n.t("Group")),
        QUESTS(orbit.app.I18n.t("Quests")),
        GATES(orbit.app.I18n.t("Gates")),
        SKYLAB(orbit.app.I18n.t("Skylab")),
        LAB(orbit.app.I18n.t("Enrichment"));

        public final String label;

        Block(String label) {
            this.label = label;
        }

        /**
         * With {@link CardLayout#SPLIT}: the card's place in the right column of its own, top to bottom, -1 for the left
         * columns: the fight and the deeds right — target, attackers, group, the results right
         * under the group, quests, gates; the ship left ({@link #leftColumn}).
         */
        int rightColumn() {
            return switch (this) {
                case TARGET -> 0;
                case ATTACKERS -> 1;
                case GROUP -> 2;
                case STATS -> 3;
                case QUESTS -> 4;
                case GATES -> 5;
                default -> -1;
            };
        }

        /** With {@link CardLayout#SPLIT}: the order in the left columns — the ship: state, ship, pet, boosters, lab, Skylab. */
        int leftColumn() {
            return switch (this) {
                case STATUS -> 0;
                case SHIP -> 1;
                case PET -> 2;
                case BOOSTERS -> 3;
                case LAB -> 4;
                case SKYLAB -> 5;
                default -> -1;
            };
        }

        /** The order of the cards with {@link CardLayout#SPLIT}: the left ones, then the right column's. */
        int splitOrder() {
            return rightColumn() >= 0 ? 100 + rightColumn() : leftColumn();
        }

        /** The column on the map: the fight and the results right, the ship and its state left. */
        boolean right() {
            return this == TARGET || this == ATTACKERS || this == BOOSTERS || this == STATS;
        }
    }

    public enum Place {
        SIDE(orbit.app.I18n.t("On the side")),
        MAP(orbit.app.I18n.t("On the map")),
        BOTH(orbit.app.I18n.t("On the side and on the map")),
        HIDDEN(orbit.app.I18n.t("Hide"));

        public final String label;

        Place(String label) {
            this.label = label;
        }

        public boolean side() {
            return this == SIDE || this == BOTH;
        }

        public boolean map() {
            return this == MAP || this == BOTH;
        }

        /**
         * The choices offered: the map has the reference bot's overlays only (what the reference bot does not draw on the map goes to the
         * side panel only), so a block is beside it or hidden.
         */
        public static List<Place> choices() {
            return List.of(SIDE, HIDDEN);
        }

        /** The former on-map and both-places choices: beside the map now. */
        static Place normalized(Place p) {
            return p == MAP || p == BOTH ? SIDE : p;
        }
    }

    /** The parts of the account view around the map, each to show or hide. */
    public enum Section {
        HEADER(orbit.app.I18n.t("Header")),
        SIDE(orbit.app.I18n.t("Side panel")),
        LOG(orbit.app.I18n.t("Log"));

        public final String label;

        Section(String label) {
            this.label = label;
        }
    }

    /** {@code local/ui.properties}; another file with {@code -Dorbit.ui.file=…} (tools that draw the window). */
    static final Path FILE = Path.of(System.getProperty("orbit.ui.file", "local/ui.properties"));
    private static final ViewSettings SHARED = load(FILE);

    private final Path file;
    private final Map<Block, Place> places = new EnumMap<>(Block.class);
    private final Map<Section, Boolean> shown = new EnumMap<>(Section.class);
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    private ViewSettings(Path file) {
        this.file = file;
        for (Block b : Block.values()) {
            places.put(b, Place.SIDE);
        }
        for (Section s : Section.values()) {
            shown.put(s, true);
        }
    }

    /** How the group's and the targets' bars write hull and shield. */
    public enum Numbers {
        EXACT(orbit.app.I18n.t("Numbers (245 300 / 250 000)")),
        PERCENT(orbit.app.I18n.t("Percent (98%)")),
        BOTH(orbit.app.I18n.t("Numbers and percent"));

        public final String label;

        Numbers(String label) {
            this.label = label;
        }
    }

    private Numbers numbers = Numbers.EXACT;

    /** How the side panel lays its cards out (to be tried, and undone with one click). */
    public enum CardLayout {
        SPLIT(orbit.app.I18n.t("Ship on the left, combat and tasks on the right")),
        MASONRY(orbit.app.I18n.t("As before — by the shortest column"));

        public final String label;

        CardLayout(String label) {
            this.label = label;
        }
    }

    private CardLayout cardLayout = CardLayout.SPLIT;

    public synchronized CardLayout cardLayout() {
        return cardLayout;
    }

    public void setCardLayout(CardLayout l) {
        synchronized (this) {
            cardLayout = l;
        }
        changed();
    }
    /** Under the map's marks: the game's minimap picture, a dark ground, or the reference bot's slate. */
    public enum MapBackground {
        PICTURE(orbit.app.I18n.t("Game picture")),
        DARK(orbit.app.I18n.t("Dark")),
        SLATE(orbit.app.I18n.t("Blue-gray"));

        public final String label;

        MapBackground(String label) {
            this.label = label;
        }
    }

    private MapBackground mapBackground = MapBackground.PICTURE;

    public synchronized MapBackground mapBackground() {
        return mapBackground;
    }

    public void setMapBackground(MapBackground b) {
        synchronized (this) {
            mapBackground = b;
        }
        changed();
    }

    public synchronized Numbers numbers() {
        return numbers;
    }

    public void setNumbers(Numbers n) {
        synchronized (this) {
            numbers = n;
        }
        changed();
    }

    public static ViewSettings shared() {
        return SHARED;
    }

    /**
     * The light mode for many accounts (user's choice 2026-12-05, docs/PLAN.md «Нагрузка»): the overviews («All», the
     * groups) draw no maps — an account's map is drawn when its own tab is opened. Off by default.
     */
    private boolean lean;

    /** How often the overviews' small maps are drawn again: 4 times a second (an account's own map — 10). */
    public static final int OVERVIEW_MS = 250;

    public synchronized boolean lean() {
        return lean;
    }

    public void setLean(boolean on) {
        synchronized (this) {
            lean = on;
        }
        changed();
    }

    /** Defaults, not saved (tests, snapshots). */
    static ViewSettings defaults() {
        return new ViewSettings(null);
    }

    static ViewSettings load(Path file) {
        ViewSettings v = new ViewSettings(file);
        if (file != null && Files.exists(file)) {
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(file)) {
                p.load(r);
                for (Section sec : Section.values()) {
                    String s = p.getProperty("section." + sec.name());
                    if (s != null) {
                        v.shown.put(sec, Boolean.parseBoolean(s));
                    }
                }
                try {
                    v.mapBackground = MapBackground.valueOf(p.getProperty("map.background", MapBackground.PICTURE.name()));
                } catch (IllegalArgumentException ignored) {
                    // an old or broken value: the picture
                }
                try {
                    v.cardLayout = CardLayout.valueOf(p.getProperty("cards.layout", CardLayout.SPLIT.name()));
                } catch (IllegalArgumentException ignored) {
                    // an old or broken value: the split
                }
                v.lean = Boolean.parseBoolean(p.getProperty("lean", "false"));
                try {
                    v.numbers = Numbers.valueOf(p.getProperty("numbers", Numbers.EXACT.name()));
                } catch (IllegalArgumentException ignored) {
                    // an old or broken value: numbers
                }
                for (Block b : Block.values()) {
                    String s = p.getProperty("block." + b.name());
                    if (s != null) {
                        try {
                            v.places.put(b, Place.normalized(Place.valueOf(s)));
                        } catch (IllegalArgumentException ignored) {
                            // an old or broken value: keep the default
                        }
                    }
                }
            } catch (IOException ignored) {
                // defaults
            }
        }
        return v;
    }

    public synchronized Place place(Block b) {
        return places.get(b);
    }

    public void set(Block b, Place p) {
        synchronized (this) {
            places.put(b, Place.normalized(p));
        }
        changed();
    }

    /** Every block to one place. */
    public void setAll(Place p) {
        synchronized (this) {
            for (Block b : Block.values()) {
                places.put(b, Place.normalized(p));
            }
        }
        changed();
    }

    /** True when the side panel is shown and at least one block stands beside the map. */
    public synchronized boolean anySide() {
        return shown.get(Section.SIDE) && (places.containsValue(Place.SIDE) || places.containsValue(Place.BOTH));
    }

    public synchronized boolean shown(Section s) {
        return shown.get(s);
    }

    public void show(Section s, boolean on) {
        synchronized (this) {
            shown.put(s, on);
        }
        changed();
    }

    /** Only the map: every part around it hidden (the blocks beside it move onto the map). */
    public void mapOnly() {
        synchronized (this) {
            for (Section s : Section.values()) {
                shown.put(s, false);
            }
        }
        changed();
    }

    /** True when every part around the map is hidden. */
    public synchronized boolean mapOnlyNow() {
        return !shown.containsValue(true);
    }

    /** Every part around the map shown again. */
    public void showAll() {
        synchronized (this) {
            for (Section s : Section.values()) {
                shown.put(s, true);
            }
        }
        changed();
    }

    /** True when the map shows this block: placed on it, or placed beside it while the side panel is hidden. */
    public synchronized boolean onMap(Block b) {
        Place p = places.get(b);
        return p.map() || (p.side() && !shown.get(Section.SIDE));
    }

    /** @return how to stop hearing (a view that goes: its tab closed, the window built again) */
    public Runnable onChange(Runnable r) {
        listeners.add(r);
        return () -> listeners.remove(r);
    }

    private void changed() {
        save();
        listeners.forEach(Runnable::run);
    }

    private synchronized void save() {
        if (file == null) {
            return;
        }
        Properties p = new Properties();
        places.forEach((b, pl) -> p.setProperty("block." + b.name(), pl.name()));
        shown.forEach((s, on) -> p.setProperty("section." + s.name(), String.valueOf(on)));
        p.setProperty("numbers", numbers.name());
        p.setProperty("cards.layout", cardLayout.name());
        p.setProperty("map.background", mapBackground.name());
        p.setProperty("lean", String.valueOf(lean));
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                p.store(w, "Orbit: where each block of the account view goes");
            }
        } catch (IOException ignored) {
            // a preference only
        }
    }
}
