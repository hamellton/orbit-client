package orbit.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import orbit.bot.run.Stats;
import orbit.world.WorldSnapshot;

/** The session's results as text: rewards (total and per hour), what the bot did, loot by item. */
public final class SessionSummary {

    private SessionSummary() {
    }

    /** Lines for the window's card; {@code hours} = session length. */
    public static List<String> lines(WorldSnapshot.Rewards r, Stats s, double hours) {
        List<String> out = new ArrayList<>();
        out.add(row("Uridium", r.uridium(), hours));
        out.add(row("Credits", r.credits(), hours));
        out.add(row("Experience", r.experience(), hours));
        out.add(row("Honor", r.honor(), hours));
        // what was spent (purchases, paid repairs, a gate's lives and spins, the quick transport)
        String spent = HourlyReport.spent(r.spentUridium(), r.spentCredits());
        if (spent != null) {
            out.add("Spent: " + spent);
        }
        if (s != null) {
            if (s.cubesFought() > 0) {
                out.add("Cubikons: fights " + s.cubesFought() + ", finished " + s.cubesKilled.get() + rate(s.cubesKilled.get(), hours));
            }
            out.add("NPCs killed " + s.kills.get() + rate(s.kills.get(), hours));
            Map<String, Integer> picked = s.pickedSoFar();
            if (!picked.isEmpty()) {
                List<String> parts = new ArrayList<>();
                picked.forEach((name, n) -> parts.add(name + " " + n + rate(n, hours)));
                out.add("Picked up: " + String.join(", ", parts));
            }
            out.add("Repairs " + s.repairs.get() + "   deaths " + s.deaths.get());
        }
        for (Map.Entry<String, Double> e : r.items().entrySet()) {
            String res = resource(e.getKey());
            // the hold's ore apart from the boxes picked (one ore under two names was unclear)
            out.add(row(res != null ? "In the cargo hold " + res : itemName(e.getKey()), e.getValue(), hours));
        }
        return out;
    }

    /** One line for the log at the end of a session. */
    public static String text(WorldSnapshot.Rewards r, Stats s, double hours) {
        return String.join("; ", lines(r, s, hours));
    }

    /** From a minute of play on the rate per hour is shown (a guess at first, steadier later). */
    static final double RATE_FROM_HOURS = 1.0 / 60;

    private static String row(String name, double v, double hours) {
        return name + ": " + num(v) + rate(v, hours);
    }

    private static String rate(double v, double hours) {
        return hours >= RATE_FROM_HOURS && v != 0 ? "  (" + num(v / hours) + "/h)" : "";
    }

    static String num(double v) {
        return String.format("%,.0f", v).replace(' ', ' ');
    }

    /** {@code resource_collectable_luminium} → Luminium, {@code ammunition_laser_ucb-100} → UCB-100. */
    /** An item's name for the window: a resource's Russian one when known, else readable as it is. */
    public static String displayName(String id) {
        String r = resource(id);
        return r != null ? r : itemName(id);
    }

    /** The name the client gives an item (its own texts), else {@link #displayName}. */
    public static String clientName(String id) {
        String n = orbit.world.ItemNames.of(id);
        return n != null ? n : displayName(id);
    }

    /** {@link #clientName} in the window's language (the game's texts, else the bot's own name translated). */
    public static String shownName(String id) {
        String n = orbit.world.ItemNames.shown(id);
        return n != null ? n : I18n.phrase(displayName(id));
    }

    /** A number as the window writes it (spaces between thousands). */
    public static String number(double v) {
        return num(v);
    }

    /** A resource's name for {@code resource_collectable_scrapium} and the like, {@code null} for other items. */
    static String resource(String id) {
        for (String p : new String[] {"resource_collectable_", "resource_"}) {
            if (id.startsWith(p)) {
                String ru = orbit.config.LootNames.known(id.substring(p.length()));
                return ru != null ? ru : itemName(id);
            }
        }
        return null;
    }

    static String itemName(String id) {
        return switch (id) {
            case "extra_energy" -> "Extra energy";
            case "log_disk" -> "Log disks";
            default -> {
                for (String p : new String[] {"resource_collectable_", "resource_"}) {
                    if (id.startsWith(p)) {
                        String n = id.substring(p.length()).replace('_', ' ');
                        yield Character.toUpperCase(n.charAt(0)) + n.substring(1);
                    }
                }
                for (String p : new String[] {"ammunition_laser_", "ammunition_rocket_", "ammunition_mine_",
                        "ammunition_specialammo_", "ammunition_rocketlauncher_"}) {
                    if (id.startsWith(p)) {
                        yield id.substring(p.length()).toUpperCase();
                    }
                }
                yield id;
            }
        };
    }
}
