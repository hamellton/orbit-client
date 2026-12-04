package orbit.world;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Quest titles from the game's own texts ({@code resource_quest.xml}, key {@code quest_title_<id>}, as the client's
 * {@code QuestLocale.getTitleEx}), bundled as {@code reference/maps/quest-titles-ru.json} — the server sends none
 * ({@code scripts/update-quest-titles.sh} after a game patch).
 */
public final class QuestTitles {

    private static Map<String, String> titles;

    private QuestTitles() {
    }

    private static Map<String, String> shownTexts;

    private static synchronized Map<String, String> titles() {
        if (titles == null) {
            titles = load("en");
        }
        return titles;
    }

    /** The texts in the window's language ({@code quest-titles-en.json} / {@code -uk.json}); the Russian ones for Russian. */
    private static synchronized Map<String, String> shownTexts() {
        if (shownTexts == null) {
            String lang = I18n.current().code;
            shownTexts = lang.equals("en") ? titles() : load(lang);
        }
        return shownTexts;
    }

    private static Map<String, String> load(String lang) {
        {
            Map<String, String> m = new HashMap<>();
            try (InputStream in = orbit.world.maps.MapCatalog.class.getResourceAsStream("quest-titles-" + lang + ".json")) {
                if (in != null) {
                    new ObjectMapper().readTree(in).fields().forEachRemaining(e -> m.put(e.getKey(), e.getValue().asText()));
                }
            } catch (IOException e) {
                // no titles: quests by number
            }
            return m;
        }
    }

    /** The quest's title, or {@code null} when the texts have none. */
    public static String of(int questId) {
        return titles().get(String.valueOf(questId));
    }

    /** The quest's title in the window's language (the game's English texts; Ukrainian translated), else the Russian one. */
    public static String shown(int questId) {
        String t = shownTexts().get(String.valueOf(questId));
        return t != null ? t : of(questId);
    }

    private static Map<String, String> byRussian;

    /**
     * A Russian title in the window's language ({@code null} if it is no title): the journal's lines name quests by their
     * Russian titles in angle quotes ({@link #label}).
     */
    public static synchronized String shownFor(String russian) {
        if (byRussian == null) {
            Map<String, String> m = new HashMap<>();
            Map<String, String> shown = shownTexts();
            titles().forEach((id, ru) -> {
                String t = shown.get(id);
                if (t != null) {
                    m.putIfAbsent(ru, t);
                }
            });
            byRussian = m;
        }
        return byRussian.get(russian);
    }

    /** The number and the Russian title in angle quotes, or the number alone. */
    public static String label(int questId) {
        String t = of(questId);
        return t == null ? String.valueOf(questId) : questId + " «" + t + "»";
    }

    /** Forgets the texts of the window's language (tests switch the language). */
    static synchronized void reset() {
        shownTexts = null;
        byRussian = null;
    }
}
