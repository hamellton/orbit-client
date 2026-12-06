package orbit.bot.mod;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where the program's own accounts are (docs/BLACKLIGHT.md «Following a leader who is not in the group»): each running
 * account writes its player id, name, map, position and the name of what it shoots about once a second; a follower of
 * the same program finds its leader here by id or name with no group and no friend list. An entry older than
 * {@link #STALE_MS} is not used (the account stopped or lost its connection).
 */
public final class FollowBoard {

    /** One account's place as it last wrote it. */
    public record Spot(int id, String name, int mapId, int x, int y, String targetName, boolean alive, long atMs) {
    }

    static final long STALE_MS = 10_000;
    private static final long WRITE_GAP_MS = 1_000;

    private static final Map<Integer, Spot> BY_ID = new ConcurrentHashMap<>();
    private static final Map<String, Spot> BY_NAME = new ConcurrentHashMap<>();

    private FollowBoard() {
    }

    /** Writes an account's place (no more often than once a second for the same account). */
    public static void write(int id, String name, int mapId, int x, int y, String targetName, boolean alive, long nowMs) {
        if (id == 0) {
            return;
        }
        Spot old = BY_ID.get(id);
        if (old != null && nowMs - old.atMs() < WRITE_GAP_MS && old.mapId() == mapId && old.alive() == alive) {
            return;
        }
        Spot s = new Spot(id, name == null ? "" : name, mapId, x, y, targetName, alive, nowMs);
        BY_ID.put(id, s);
        if (name != null && !name.isBlank()) {
            BY_NAME.put(name.toLowerCase(Locale.ROOT), s);
        }
    }

    /** An account of this program by its player id or name (any case), {@code null} none or stale. */
    public static Spot find(String who, long nowMs) {
        if (who == null || who.isBlank()) {
            return null;
        }
        Spot s = null;
        try {
            s = BY_ID.get(Integer.parseInt(who.strip()));
        } catch (NumberFormatException e) {
            // a name
        }
        if (s == null) {
            s = BY_NAME.get(who.strip().toLowerCase(Locale.ROOT));
        }
        return s == null || nowMs - s.atMs() > STALE_MS ? null : s;
    }

    /** For tests. */
    static void clear() {
        BY_ID.clear();
        BY_NAME.clear();
    }
}
