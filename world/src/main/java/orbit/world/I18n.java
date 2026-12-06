package orbit.world;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * The window's languages (the chosen setting): English by default, Ukrainian, Russian. The Russian text in the code is
 * the key; {@code orbit/i18n/<code>.json} maps it to the language's text, a text with no entry shows in Russian (the
 * windows are translated one by one, docs/I18N.md). The choice is remembered on the machine (Preferences) and taken at the
 * next start; {@code -Dibot.lang=ru} overrides it (the tests run in Russian, as their texts are).
 */
public final class I18n {

    public enum Lang {
        EN("en", "English"), UK("uk", "Українська"), RU("ru", "Русский");

        public final String code;
        public final String label;

        Lang(String code, String label) {
            this.code = code;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }

        static Lang of(String code) {
            for (Lang l : values()) {
                if (l.code.equalsIgnoreCase(code)) {
                    return l;
                }
            }
            return null;
        }
    }

    public static final Lang DEFAULT = Lang.EN;
    private static final Preferences PREFS = Preferences.userRoot().node("orbit/app");
    private static final String KEY = "language";
    private static volatile Lang current;
    private static volatile Map<String, String> texts;

    private I18n() {
    }

    /** The language of this run: {@code -Dibot.lang}, else the one chosen last on this machine, else English. */
    public static Lang current() {
        Lang l = current;
        if (l == null) {
            Lang forced = Lang.of(System.getProperty("ibot.lang", ""));
            Lang saved = Lang.of(PREFS.get(KEY, ""));
            l = forced != null ? forced : saved != null ? saved : DEFAULT;
            current = l;
        }
        return l;
    }

    /** The language remembered on this machine for the next starts ({@link #switchTo} changes this run's too). */
    public static void choose(Lang l) {
        PREFS.put(KEY, l.code);
        try {
            PREFS.flush();
        } catch (java.util.prefs.BackingStoreException e) {
            // kept in memory; written on exit
        }
    }

    /** The English text in the language of this run. */
    public static String t(String ru) {
        if (ru == null || current() == Lang.EN) {
            return ru;
        }
        String s = map().get(ru);
        return s == null || s.isEmpty() ? ru : s;
    }

    private static volatile java.util.regex.Pattern phrases;
    private static volatile Map<String, String> phraseTexts;

    /**
     * A line the bot built from pieces (its status, the account's state) in the language of this run: each known Russian
     * piece ({@code orbit/i18n/status-<code>.json} and {@code log-<code>.json} — the journal) replaced inside it, the longest first; numbers, names and pieces not
     * known stay. The bot and the log keep the Russian line, only the window shows this.
     */
    /** Lines translated already (the journal draws the same rows again and again); emptied at {@link #CACHE} lines. */
    private static final java.util.concurrent.ConcurrentHashMap<String, String> done =
            new java.util.concurrent.ConcurrentHashMap<>();
    static final int CACHE = 20_000;

    public static String phrase(String ru) {
        if (ru == null || ru.isEmpty() || current() == Lang.EN) {
            return ru;
        }
        String was = done.get(ru);
        if (was != null) {
            return was;
        }
        String out = translatePhrase(titles(ru)); // titles first: the pieces must not cut into them
        if (done.size() >= CACHE) {
            done.clear(); // bounded: a long run never grows it past this
        }
        done.put(ru, out);
        return out;
    }

    private static final java.util.regex.Pattern QUOTED = java.util.regex.Pattern.compile("«([^«»]{2,})»");

    /** Quest titles in angle quotes («Quest 123 «Hunt»») in the window's language. */
    private static String titles(String line) {
        if (line.indexOf('«') < 0) {
            return line;
        }
        return QUOTED.matcher(line).replaceAll(r -> {
            String t = QuestTitles.shownFor(r.group(1));
            return java.util.regex.Matcher.quoteReplacement(t != null ? "«" + t + "»" : r.group());
        });
    }

    /** A log message's format: its pieces around the values, and the pieces translated. */
    private record Template(java.util.regex.Pattern pattern, java.util.List<String> translated) {
    }

    private static volatile java.util.List<Template> templates;

    /**
     * The log formats in this language ({@code log-templates-<code>.json}: the pieces of each {@code "… {} …"} format and
     * their translation, the longest formats first): a line that fits one gets the whole translated format with its
     * values put in — the short joining words then come right («Goal: X at 450 (at …, we at …)»).
     */
    private static java.util.List<Template> templates() {
        java.util.List<Template> t = templates;
        if (t == null) {
            java.util.List<Template> out = new java.util.ArrayList<>();
            try (InputStream in = I18n.class.getResourceAsStream("/orbit/i18n/log-templates-" + current().code + ".json")) {
                if (in != null) {
                    var list = new ObjectMapper().readTree(in);
                    for (var e : list) {
                        StringBuilder re = new StringBuilder("^");
                        java.util.List<String> tr = new java.util.ArrayList<>();
                        var ps = e.path("p");
                        for (int i = 0; i < ps.size(); i++) {
                            if (i > 0) {
                                re.append("(.*?)");
                            }
                            re.append(java.util.regex.Pattern.quote(ps.get(i).asText()));
                            tr.add(e.path("t").get(i).asText());
                        }
                        out.add(new Template(java.util.regex.Pattern.compile(re.append("$").toString(),
                                java.util.regex.Pattern.DOTALL), tr));
                    }
                }
            } catch (java.io.IOException | RuntimeException e) {
                // no templates: pieces only
            }
            t = java.util.List.copyOf(out);
            templates = t;
        }
        return t;
    }

    private static String translatePhrase(String ru) {
        pieces(""); // loads the pieces
        String whole = phraseTexts.get(ru);
        if (whole != null) {
            return whole; // a line the code writes as it is: before a format «guns: {}» takes its head
        }
        String t = templated(ru, 0);
        return units(pieces(t != null ? t : ru));
    }

    private static final java.util.regex.Pattern UNIT =
            java.util.regex.Pattern.compile("(?<=\\d)(\\s?)(s|h|min|pcs)(?![А-Яа-яЁёA-Za-z])");
    /** A short preposition before a map's name («on 3-4», «from 5-3»): the pieces file's «#on-», «#from-», «#to-», «#in-», «#at-». */
    private static final java.util.regex.Pattern MAP_WORD =
            java.util.regex.Pattern.compile("(?<![А-Яа-яЁёA-Za-z])(on|from|to|in|at)(?= \\d{1,2}-(?:\\d|BL))");

    /** Units after a number («5 s», «24 h», «7 min», «10 pcs») — too short to be pieces: the pieces file's «#s», «#h», «#min», «#pcs». */
    private static String units(String line) {
        if (!line.matches("(?s).*[a-z].*")) {
            return line;
        }
        Map<String, String> m = phraseTexts;
        String out = UNIT.matcher(line).replaceAll(r -> {
            String u = m == null ? null : m.get("#" + r.group(2));
            return java.util.regex.Matcher.quoteReplacement(u == null ? r.group() : r.group(1) + u);
        });
        return MAP_WORD.matcher(out).replaceAll(r -> {
            String u = m == null ? null : m.get("#" + r.group(1) + "-");
            return java.util.regex.Matcher.quoteReplacement(u == null ? r.group() : u);
        });
    }

    /**
     * The line through the first format it fits, its values left as they are unless a value fits a format itself
     * («Config «X»: error: working map 5 unknown» = a format around a check's format), a few levels deep;
     * {@code null} when no format fits. The pieces then go over the whole line: a format's value may be cut at its first
     * space (the Russian «collect» | «cargo boxes 0»), and the Russian words must stay together to be found.
     */
    private static String templated(String ru, int depth) {
        if (depth >= 4) {
            return null;
        }
        for (Template tm : templates()) {
            java.util.regex.Matcher m = tm.pattern().matcher(ru);
            if (m.matches()) {
                StringBuilder out = new StringBuilder(tm.translated().get(0));
                for (int i = 1; i < tm.translated().size(); i++) {
                    String v = m.group(i);
                    String tv = v.length() < ru.length() ? templated(v, depth + 1) : null;
                    if (tv == null) {
                        tv = ItemNames.shownFor(v); // «Storage: Diametrion 10 → 13» in Russian: an item's Russian name as a value
                    }
                    out.append(tv != null ? tv : v).append(tm.translated().get(i));
                }
                return out.toString();
            }
        }
        return null;
    }

    /** The known pieces replaced inside the line (the values of a format, or a line no format fits). */
    private static String pieces(String ru) {
        java.util.regex.Pattern p = phrases;
        Map<String, String> m = phraseTexts;
        if (p == null) {
            m = new HashMap<>(loadFile("log-" + current().code));
            java.util.List<String> keys = new java.util.ArrayList<>(m.keySet());
            keys.removeIf(k -> k.isBlank() || k.startsWith("#")); // «#…»: units, not pieces
            keys.sort((a, b) -> b.length() - a.length());
            StringBuilder alt = new StringBuilder();
            for (String k : keys) {
                if (alt.length() > 0) {
                    alt.append('|');
                }
                // a piece that starts or ends with a letter matches whole words only (the Russian «exit» not inside «exits»)
                String letter = "[А-Яа-яЁёA-Za-z]";
                alt.append(Character.isLetter(k.charAt(0)) ? "(?<!" + letter + ")" : "")
                        .append(java.util.regex.Pattern.quote(k))
                        .append(Character.isLetter(k.charAt(k.length() - 1)) ? "(?!" + letter + ")" : "");
            }
            p = java.util.regex.Pattern.compile(alt.length() == 0 ? "(?!)" : alt.toString());
            phraseTexts = m;
            phrases = p;
        }
        Map<String, String> texts = m;
        return p.matcher(ru).replaceAll(r -> java.util.regex.Matcher.quoteReplacement(texts.getOrDefault(r.group(), r.group())));
    }

    /** {@link #t} with each {@code {}} replaced by the next argument, in order. */
    public static String f(String ru, Object... args) {
        String s = t(ru);
        StringBuilder out = new StringBuilder();
        int from = 0;
        for (Object a : args) {
            int at = s.indexOf("{}", from);
            if (at < 0) {
                break;
            }
            out.append(s, from, at).append(a);
            from = at + 2;
        }
        return out.append(s.substring(from)).toString();
    }

    private static Map<String, String> map() {
        Map<String, String> m = texts;
        if (m == null) {
            m = load(current());
            texts = m;
        }
        return m;
    }

    public static Map<String, String> load(Lang l) {
        if (l == Lang.EN) {
            return Map.of();
        }
        return loadFile(l.code);
    }

    private static Map<String, String> loadFile(String name) {
        try (InputStream in = I18n.class.getResourceAsStream("/orbit/i18n/" + name + ".json")) {
            if (in == null) {
                return Map.of();
            }
            return new HashMap<>(new ObjectMapper().readValue(in, new TypeReference<Map<String, String>>() { }));
        } catch (java.io.IOException e) {
            return Map.of();
        }
    }

    /** Values translated once per language ({@link #cached}): emptied when the language changes. */
    private static final java.util.concurrent.ConcurrentHashMap<String, Object> CACHED =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * A value built from translated texts (a list of choices, a column's titles): built again after the language
     * changes, the same object within one language (code may compare it by identity).
     */
    @SuppressWarnings("unchecked")
    public static <T> T cached(String key, java.util.function.Supplier<T> build) {
        return (T) CACHED.computeIfAbsent(current().code + "|" + key, k -> build.get());
    }

    /**
     * Switches the windows' language at once (no restart): every cache of translated text is emptied; the windows are
     * built again by the caller. The choice is remembered on the machine as with {@link #choose}.
     */
    public static void switchTo(Lang l) {
        choose(l);
        use(l);
        swingTexts();
    }

    /** For tests: this run's language. */
    public static void use(Lang l) {
        current = l;
        texts = null;
        phrases = null;
        phraseTexts = null;
        templates = null;
        done.clear();
        QuestTitles.reset();
        ItemNames.reset();
        CACHED.clear();
    }

    /** Swing's own buttons (Yes, No, OK, Cancel) in the language of this run. */
    public static void swingTexts() {
        javax.swing.UIManager.put("OptionPane.yesButtonText", t("Yes"));
        javax.swing.UIManager.put("OptionPane.noButtonText", t("No"));
        javax.swing.UIManager.put("OptionPane.okButtonText", t("OK"));
        javax.swing.UIManager.put("OptionPane.cancelButtonText", t("Cancel"));
        // the window's language for Swing's own texts; numbers keep the machine's format (the bot's «3 000»)
        java.util.Locale.setDefault(java.util.Locale.Category.DISPLAY, java.util.Locale.forLanguageTag(current().code));
    }
}
