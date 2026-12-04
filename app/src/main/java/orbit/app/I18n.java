package orbit.app;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * The window's languages (user's choice 2026-12-04): English by default, Ukrainian, Russian. The Russian text in the code is
 * the key; {@code orbit/app/i18n/<code>.json} maps it to the language's text, a text with no entry shows in Russian (the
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

    static Map<String, String> load(Lang l) {
        if (l == Lang.RU) {
            return Map.of();
        }
        try (InputStream in = I18n.class.getResourceAsStream("/orbit/app/i18n/" + l.code + ".json")) {
            if (in == null) {
                return Map.of();
            }
            return new HashMap<>(new ObjectMapper().readValue(in, new TypeReference<Map<String, String>>() { }));
        } catch (java.io.IOException e) {
            return Map.of();
        }
    }

    /** For tests: this run's language. */
    static void use(Lang l) {
        current = l;
        texts = null;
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
