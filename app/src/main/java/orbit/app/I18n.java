package orbit.app;

/**
 * The window texts' translation (docs/I18N.md) — {@link orbit.world.I18n}, kept here under its old name so the windows'
 * calls stay short ({@code orbit.app.I18n.t("…")}).
 */
public final class I18n {

    public static final orbit.world.I18n.Lang DEFAULT = orbit.world.I18n.DEFAULT;

    private I18n() {
    }

    public static String t(String ru) {
        return orbit.world.I18n.t(ru);
    }

    public static String f(String ru, Object... args) {
        return orbit.world.I18n.f(ru, args);
    }

    /** A line built from pieces (a log format, a check, an error) in the chosen language: {@link orbit.world.I18n#phrase}. */
    public static String phrase(String ru) {
        return orbit.world.I18n.phrase(ru);
    }

    public static orbit.world.I18n.Lang current() {
        return orbit.world.I18n.current();
    }

    public static orbit.world.I18n.Lang chosen() {
        return orbit.world.I18n.chosen();
    }

    public static void choose(orbit.world.I18n.Lang l) {
        orbit.world.I18n.choose(l);
    }

    public static void swingTexts() {
        orbit.world.I18n.swingTexts();
    }
}
