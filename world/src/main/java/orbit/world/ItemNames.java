package orbit.world;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Item names as the client shows them, from the game's own texts ({@code resource_items.xml}, key
 * {@code items_<lootId>_fullname}), bundled as {@code reference/maps/item-names-ru.json}
 * ({@code scripts/update-item-names.sh} after a game patch).
 */
public final class ItemNames {

    private static Map<String, String> names;

    private ItemNames() {
    }

    private static Map<String, String> shownTexts;

    private static synchronized Map<String, String> names() {
        if (names == null) {
            names = load("en");
        }
        return names;
    }

    /** The texts in the window's language ({@code item-names-en.json} / {@code -uk.json}); the Russian ones for Russian. */
    private static synchronized Map<String, String> shownTexts() {
        if (shownTexts == null) {
            String lang = I18n.current().code;
            shownTexts = lang.equals("en") ? names() : load(lang);
        }
        return shownTexts;
    }

    private static Map<String, String> load(String lang) {
        {
            Map<String, String> m = new HashMap<>();
            try (InputStream in = orbit.world.maps.MapCatalog.class.getResourceAsStream("item-names-" + lang + ".json")) {
                if (in != null) {
                    new ObjectMapper().readTree(in).fields().forEachRemaining(e -> m.put(e.getKey(), e.getValue().asText()));
                }
            } catch (IOException e) {
                // no names: the ids as they are
            }
            return m;
        }
    }

    /**
     * The client's name of a loot id ({@code resource_blueprint_zeus-part} → the Russian «Blueprint fragment («Zeus»)»), or
     * {@code null} when the texts have none; a collectable is looked for with and without {@code collectable_}.
     */
    public static String of(String lootId) {
        if (lootId == null) {
            return null;
        }
        Map<String, String> m = names();
        String n = m.get(lootId);
        if (n == null && lootId.startsWith("resource_collectable_")) {
            n = m.get("resource_" + lootId.substring("resource_collectable_".length()));
        } else if (n == null && lootId.startsWith("resource_")) {
            n = m.get("resource_collectable_" + lootId.substring("resource_".length()));
        }
        return n;
    }

    /** The item's name in the window's language (the game's English texts; Ukrainian translated), else the Russian one. */
    public static String shown(String lootId) {
        String ru = of(lootId);
        if (ru == null || I18n.current() == I18n.Lang.EN) {
            return ru;
        }
        Map<String, String> m = shownTexts();
        String n = m.get(lootId);
        if (n == null && lootId.startsWith("resource_collectable_")) {
            n = m.get("resource_" + lootId.substring("resource_collectable_".length()));
        } else if (n == null && lootId.startsWith("resource_")) {
            n = m.get("resource_collectable_" + lootId.substring("resource_".length()));
        }
        return n != null ? n : ru;
    }

    private static Map<String, String> byRussian;

    /** A Russian item name in the window's language ({@code null} if it is no name the texts know). */
    public static synchronized String shownFor(String russian) {
        if (I18n.current() == I18n.Lang.EN) {
            return null;
        }
        if (byRussian == null) {
            Map<String, String> m = new HashMap<>();
            Map<String, String> shown = shownTexts();
            names().forEach((id, ru) -> {
                String t = shown.get(id);
                if (t != null) {
                    m.putIfAbsent(ru, t);
                }
            });
            byRussian = m;
        }
        return byRussian.get(russian);
    }

    /** Forgets the texts of the window's language (tests switch the language). */
    static synchronized void reset() {
        shownTexts = null;
        byRussian = null;
    }
}
