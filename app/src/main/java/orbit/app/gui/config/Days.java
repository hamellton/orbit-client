package orbit.app.gui.config;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Days of a timetable window as text in Russian short day names: all, a range, a list. */
final class Days {

    /** Translated anew after a change of the window's language; the same object within one language. */
    static List<String> SHORT() {
        return orbit.world.I18n.cached("orbit/app/gui/config/Days.java#SHORT", () -> List.of(orbit.app.I18n.t("Mon"), orbit.app.I18n.t("Tue"), orbit.app.I18n.t("Wed"), orbit.app.I18n.t("Thu"), orbit.app.I18n.t("Fri"), orbit.app.I18n.t("Sat"), orbit.app.I18n.t("Sun")));
    }

    private Days() {
    }

    static String text(Set<DayOfWeek> days) {
        if (days.isEmpty() || days.size() == 7) {
            return orbit.app.I18n.t("all");
        }
        EnumSet<DayOfWeek> d = EnumSet.copyOf(days);
        if (d.equals(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))) {
            return orbit.app.I18n.t("Mon-Fri");
        }
        return d.stream().map(x -> SHORT().get(x.ordinal())).collect(Collectors.joining(", "));
    }

    static Set<DayOfWeek> parse(String text) {
        String t = text.strip();
        if (t.isEmpty() || t.equalsIgnoreCase(orbit.app.I18n.t("all"))) {
            return Set.of();
        }
        EnumSet<DayOfWeek> out = EnumSet.noneOf(DayOfWeek.class);
        for (String part : t.split("[,; ]+")) {
            if (part.isBlank()) {
                continue;
            }
            String[] range = part.split("-");
            int from = index(range[0]);
            int to = range.length > 1 ? index(range[1]) : from;
            for (int i = from; ; i = (i + 1) % 7) {
                out.add(DayOfWeek.of(i + 1));
                if (i == to) {
                    break;
                }
            }
        }
        return out;
    }

    private static int index(String s) {
        for (int i = 0; i < 7; i++) {
            if (SHORT().get(i).equalsIgnoreCase(s.strip())) {
                return i;
            }
        }
        throw new IllegalArgumentException(orbit.app.I18n.t("day «") + s + orbit.app.I18n.t("»: must be Mon…Sun, «Mon-Fri» or «all»"));
    }
}
