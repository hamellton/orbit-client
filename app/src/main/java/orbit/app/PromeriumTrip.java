package orbit.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import orbit.world.WorldSnapshot;

/**
 * The promerium trip of a starter on the palladium stage (docs/LEVELING.md «Promerium trips», the chosen setting): the
 * Nostromo collects palladium and kills no NPCs, so the engines' promerium is never topped up. When the engines' lab
 * falls below {@link #LOW} the account leaves the Nostromo for its main ship (the plan's best ship owned, its full
 * gear) and kills Kristallin and Kristallon on its company's x-7 with all NPC cargo picked ({@code Leveling <faction>
 * Promerium}); the cargo's promerium goes into the engines at once. Back to the Nostromo and the palladium at
 * {@link #FULL}, or after {@link #MAX_MS} at most (then no new trip for {@link #AFTER_CAPPED_MS}).
 */
final class PromeriumTrip {

    /** The engines' lab below this (its units: 10 a promerium) — the trip. */
    static final long LOW = 2_000;
    /**
     * The engines' lab at this — back to the palladium (10 000 at first; 7 000 since 2026-12-10, chosen: on some mains the
     * trip reached only 2 400–4 200 in its 3 h).
     */
    static final long FULL = 7_000;
    /** A trip's longest time: the promerium may not drop as hoped. */
    static final long MAX_MS = 3 * 3_600_000L;
    /** After a trip ended by its time: no new one this long. */
    static final long AFTER_CAPPED_MS = 3 * 3_600_000L;

    /** The lab's engines (drives) in {@code LabUpdateItemRequest} numbering. */
    static final int DRIVE = 2;

    enum Want { NONE, TRIP, BACK }

    private PromeriumTrip() {
    }

    static String config(int faction) {
        return switch (faction) {
            case 1 -> "Leveling MMO Promerium";
            case 2 -> "Leveling EIC Promerium";
            case 3 -> "Leveling VRU Promerium";
            default -> null;
        };
    }

    static boolean isTripConfig(String name) {
        return name != null && name.startsWith("Leveling ") && name.endsWith(" Promerium");
    }

    /** The engines' lab units left, {@code -1} while the lab is not read yet. */
    static long drive(WorldSnapshot w) {
        if (w == null || w.inventory() == null) {
            return -1;
        }
        WorldSnapshot.Lab lab = w.inventory().lab();
        if (lab == null || lab.items().isEmpty() && lab.nanos() == 0) {
            return -1;
        }
        WorldSnapshot.Enrichment e = lab.items().get(DRIVE);
        return e == null ? 0 : e.left();
    }

    /**
     * What the account should fly now (the palladium stage collecting, no Sunday Zeta, no Trinity run).
     *
     * @param onTrip      the account plays the trip's config
     * @param drive       the engines' lab units, {@code -1} not known
     * @param inGate      the ship is in a gate or another instance (never left from there)
     * @param sinceStart  how long the trip has gone on (ms)
     * @param sinceCapped how long ago a trip ended by its time (ms; long ago when never)
     */
    static Want decide(boolean onTrip, long drive, boolean inGate, long sinceStart, long sinceCapped) {
        if (onTrip) {
            if (inGate) {
                return Want.TRIP;
            }
            return drive >= FULL || sinceStart >= MAX_MS ? Want.BACK : Want.TRIP;
        }
        return drive >= 0 && drive < LOW && sinceCapped >= AFTER_CAPPED_MS ? Want.TRIP : Want.NONE;
    }

    static Path file(String account) {
        return Path.of("local", "promerium-trip-" + account.replaceAll("[^\\w.@-]", "_") + ".properties");
    }

    /** When the running trip began ({@code 0}: none). */
    static long startedAt(String account) {
        return read(account).getOrDefault("started", 0L);
    }

    /** When the last trip ended by its time ({@code 0}: never). */
    static long cappedAt(String account) {
        return read(account).getOrDefault("capped", 0L);
    }

    static void markStarted(String account, long nowMs) {
        write(account, nowMs, cappedAt(account));
    }

    /** The trip is over; {@code capped}: by its time, not by the engines filled. */
    static void markEnded(String account, long nowMs, boolean capped) {
        write(account, 0, capped ? nowMs : cappedAt(account));
    }

    private static java.util.Map<String, Long> read(String account) {
        Path f = file(account);
        if (!Files.exists(f)) {
            return java.util.Map.of();
        }
        Properties p = new Properties();
        try (var in = Files.newBufferedReader(f)) {
            p.load(in);
            java.util.Map<String, Long> out = new java.util.HashMap<>();
            for (String k : p.stringPropertyNames()) {
                out.put(k, Long.parseLong(p.getProperty(k).strip()));
            }
            return out;
        } catch (IOException | RuntimeException e) {
            LevelWatch.LOG.warn("promerium: trip state not read ({})", e.getMessage());
            return java.util.Map.of();
        }
    }

    private static void write(String account, long started, long capped) {
        Properties p = new Properties();
        p.setProperty("started", Long.toString(started));
        p.setProperty("capped", Long.toString(capped));
        Path f = file(account);
        try {
            Files.createDirectories(f.toAbsolutePath().getParent());
            try (var out = Files.newBufferedWriter(f)) {
                p.store(out, "promerium trip (docs/LEVELING.md «Promerium trips»)");
            }
        } catch (IOException e) {
            LevelWatch.LOG.warn("promerium: trip state not saved ({})", e.getMessage());
        }
    }
}
