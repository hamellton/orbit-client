package orbit.world;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * The window's languages (user's choice 2026-12-04): English by default, Ukrainian, Russian. The Russian text in the code is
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

        /** «The language changes after a restart», in this language. */
        public String restartNote() {
            return switch (this) {
                case EN -> "The language will change after the program restarts.";
                case UK -> "Мова зміниться після перезапуску програми.";
                case RU -> "Язык сменится после перезапуска программы.";
            };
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

    /** The language for the next start, remembered on this machine (the windows change after a restart). */
    public static void choose(Lang l) {
        PREFS.put(KEY, l.code);
        try {
            PREFS.flush();
        } catch (java.util.prefs.BackingStoreException e) {
            // kept in memory; written on exit
        }
    }

    /** The language chosen for the next start (may differ from {@link #current()} until a restart). */
    public static Lang chosen() {
        Lang saved = Lang.of(PREFS.get(KEY, ""));
        return saved != null ? saved : current();
    }

    /** The Russian text in the language of this run. */
    public static String t(String ru) {
        if (ru == null || current() == Lang.RU) {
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
        if (ru == null || ru.isEmpty() || current() == Lang.RU) {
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

    /** Quest titles in angle quotes («Квест 123 «Охота»») in the window's language. */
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
     * values put in — the short joining words then come right («Цель: X в 450 (у …, мы у …)»).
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
        return translatePhrase(ru, 0);
    }

    /**
     * A format's values are lines too («Конфиг «X»: ошибка: рабочая карта 5 неизвестна» = a format around a check's
     * format): each value is translated the same way, a few levels deep.
     */
    private static String translatePhrase(String ru, int depth) {
        if (depth < 4) {
            for (Template tm : templates()) {
                java.util.regex.Matcher m = tm.pattern().matcher(ru);
                if (m.matches()) {
                    StringBuilder out = new StringBuilder(tm.translated().get(0));
                    for (int i = 1; i < tm.translated().size(); i++) {
                        String v = m.group(i);
                        out.append(v.length() < ru.length() ? translatePhrase(v, depth + 1) : pieces(v))
                                .append(tm.translated().get(i));
                    }
                    return out.toString();
                }
            }
        }
        return pieces(ru);
    }

    /** The known pieces replaced inside the line (the values of a format, or a line no format fits). */
    private static String pieces(String ru) {
        java.util.regex.Pattern p = phrases;
        Map<String, String> m = phraseTexts;
        if (p == null) {
            m = new HashMap<>(loadFile("log-" + current().code));
            m.putAll(loadFile("status-" + current().code));
            java.util.List<String> keys = new java.util.ArrayList<>(m.keySet());
            keys.removeIf(String::isBlank);
            keys.sort((a, b) -> b.length() - a.length());
            StringBuilder alt = new StringBuilder();
            for (String k : keys) {
                if (alt.length() > 0) {
                    alt.append('|');
                }
                // a piece that starts or ends with a letter matches whole words only («выход» not inside «выходит»)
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
        if (l == Lang.RU) {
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
    }

    /** Swing's own buttons (Yes, No, OK, Cancel) in the language of this run. */
    public static void swingTexts() {
        javax.swing.UIManager.put("OptionPane.yesButtonText", t("Да"));
        javax.swing.UIManager.put("OptionPane.noButtonText", t("Нет"));
        javax.swing.UIManager.put("OptionPane.okButtonText", t("ОК"));
        javax.swing.UIManager.put("OptionPane.cancelButtonText", t("Отмена"));
        java.util.Locale.setDefault(java.util.Locale.forLanguageTag(current().code));
    }
}
