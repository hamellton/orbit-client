package orbit.world.maps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Which NPCs live on which map, by the names the game shows ({@code -=[ Protegit ]=-}). Neither the client nor
 * the reference bot has this: the reference bot learns it while flying, and so does the bot — the bundled start
 * ({@code reference/maps/npc-maps.json}, from the recorded sessions) plus every NPC seen since
 * ({@code local/npc-maps.json}, shared by all accounts).
 */
public final class NpcMaps {

    static final Path LEARNED = Path.of("local", "npc-maps.json");
    private static final ObjectMapper JSON = new ObjectMapper();
    private static NpcMaps shared;

    private final Map<Integer, Set<String>> known = new TreeMap<>();
    private final Path file;

    NpcMaps(Path file) {
        this.file = file;
    }

    /** The bundled start and what was learned on this computer. */
    public static synchronized NpcMaps shared() {
        if (shared == null) {
            NpcMaps m = new NpcMaps(LEARNED);
            try (InputStream in = NpcMaps.class.getResourceAsStream("npc-maps.json")) {
                if (in != null) {
                    m.read(JSON.readTree(in));
                }
            } catch (IOException e) {
                // the start is only a help: without it the bot learns from scratch
            }
            try {
                if (Files.exists(LEARNED)) {
                    m.read(JSON.readTree(LEARNED.toFile()));
                }
            } catch (IOException e) {
                // a broken file is rewritten with what is learned next
            }
            shared = m;
        }
        return shared;
    }

    /**
     * NPCs that live only on some maps ({@code "only"} in the bundled file): seen elsewhere they came with a special
     * event (the user, 2026-11-12: Boss Kristallon lives on x-7 and 4-5, elsewhere only in events).
     */
    private final Map<String, Set<Integer>> only = new TreeMap<>();

    /**
     * NPCs made for a group ({@code "group"} in the bundled file): fixed in place, far too strong for one ship
     * (official «Blacklight FAQ», 2018: Invoke XVI 36 million HP, Mindfire Behemoth 135 million, rewards to the top
     * damage dealers). A quest to kill them is not for the bot.
     */
    private final Set<String> group = new TreeSet<>();

    /** An NPC for a group, not for one ship. */
    public synchronized boolean forGroup(String name) {
        return group.contains(name);
    }

    void read(JsonNode root) {
        root.path("group").forEach(n -> group.add(n.asText()));
        root.path("only").fields().forEachRemaining(e -> {
            Set<Integer> maps = new TreeSet<>();
            e.getValue().forEach(n -> maps.add(n.asInt()));
            only.put(e.getKey(), maps);
        });
        root.fields().forEachRemaining(e -> {
            try {
                int map = Integer.parseInt(e.getKey());
                for (JsonNode n : e.getValue()) {
                    known.computeIfAbsent(map, k -> new TreeSet<>()).add(n.asText());
                }
            } catch (NumberFormatException ignored) {
                // not a map id
            }
        });
    }

    /** An NPC seen on a map; kept when new (true then). */
    public synchronized boolean learn(int map, String name) {
        if (map <= 0 || name == null || name.isBlank()) {
            return false;
        }
        if (!known.computeIfAbsent(map, k -> new TreeSet<>()).add(name)) {
            return false;
        }
        save();
        return true;
    }

    /** The NPCs known on a map (as the game names them), those that live only elsewhere left out. */
    public synchronized Set<String> on(int map) {
        Set<String> out = new TreeSet<>(known.getOrDefault(map, Set.of()));
        out.removeIf(n -> only.containsKey(n) && !only.get(n).contains(map));
        return Set.copyOf(out);
    }

    /** The maps with any NPC known. */
    public synchronized Set<Integer> maps() {
        return Set.copyOf(known.keySet());
    }

    private void save() {
        if (file == null) {
            return;
        }
        try {
            ObjectNode root = JSON.createObjectNode();
            known.forEach((map, names) -> {
                ArrayNode a = root.putArray(String.valueOf(map));
                names.forEach(a::add);
            });
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, JSON.writerWithDefaultPrettyPrinter().writeValueAsString(root));
        } catch (IOException e) {
            // learning goes on in memory
        }
    }

    /** For tests: nothing on disk, nothing bundled. */
    public static NpcMaps inMemory() {
        return new NpcMaps(null);
    }
}
