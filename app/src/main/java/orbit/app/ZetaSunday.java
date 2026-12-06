package orbit.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Zeta on Sundays for the starters on the palladium stage (docs/LEVELING.md «Zeta по воскресеньям», the user's choice
 * 2026-12-02): on the server's Sunday (the gates' rewards are doubled then) the account leaves the Nostromo for its main
 * ship with its full gear, builds Zeta with the extra energy the palladium brought and runs it ({@code Leveling <faction>
 * Zeta}); once the energy is spent (the gate module has nothing to spin) and the ship is out of the gate — back to the
 * Nostromo and the palladium, that Sunday done.
 */
final class ZetaSunday {

    /** The server's day: Europe/Berlin, as the login calendar's. */
    static final ZoneId SERVER = ZoneId.of("Europe/Berlin");

    /** The gate module's status when the builder has no energy left (GateModule.spin). */
    static final String NO_ENERGY = "nothing to spin with";

    /** The gate module's status when no gate can be run or built (GateModule: it follows the {@link #NO_ENERGY} line). */
    static final String NOTHING_TO_RUN = "nothing to run";

    enum Want { NONE, ZETA, BACK }

    /**
     * The extra energy is spent: the module said so, or it has nothing to run while the builder shows no energy for a
     * spin. The module's «nothing to spin with» is followed at once by «nothing to run», so the status read between the
     * rounds was mostly the second line and the starters stood at the base for hours (live 2026-12-06).
     *
     * @param status  the gate module's last status, {@code null} none
     * @param samples the builder's extra energy, {@code -1} not known yet
     */
    static boolean energyOut(String status, double samples) {
        if (status == null) {
            return false;
        }
        return status.contains(NO_ENERGY) || status.contains(NOTHING_TO_RUN) && samples >= 0 && samples < 1;
    }

    private ZetaSunday() {
    }

    static boolean sunday(long nowMs) {
        return today(nowMs).getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    static LocalDate today(long nowMs) {
        return java.time.Instant.ofEpochMilli(nowMs).atZone(SERVER).toLocalDate();
    }

    static String config(int faction) {
        return switch (faction) {
            case 1 -> "Leveling MMO Zeta";
            case 2 -> "Leveling EIC Zeta";
            case 3 -> "Leveling VRU Zeta";
            default -> null;
        };
    }

    static boolean isZetaConfig(String name) {
        return name != null && name.startsWith("Leveling ") && name.endsWith(" Zeta");
    }

    /**
     * What the account should fly now. Sunday and not done: Zeta — till the energy is out with the ship out of the gate,
     * then back. Not Sunday (or done) while on Zeta: back once out of the gate.
     *
     * @param energyOut the gate module says it has nothing to spin (only counted while on the Zeta config)
     */
    static Want decide(boolean sunday, boolean doneToday, boolean onZeta, boolean inGate, boolean energyOut) {
        if (sunday && !doneToday) {
            return onZeta && energyOut && !inGate ? Want.BACK : Want.ZETA;
        }
        if (onZeta) {
            return inGate ? Want.ZETA : Want.BACK;
        }
        return Want.NONE;
    }

    static Path file(String account) {
        return Path.of("local", "zeta-sunday-" + account + ".txt");
    }

    /** This Sunday's Zeta is over for the account (the energy spent). */
    static boolean doneToday(String account, long nowMs) {
        try {
            Path f = file(account);
            return Files.exists(f) && today(nowMs).toString().equals(Files.readString(f).strip());
        } catch (IOException e) {
            return false;
        }
    }

    static void markDone(String account, long nowMs) {
        try {
            Files.createDirectories(file(account).toAbsolutePath().getParent());
            Files.writeString(file(account), today(nowMs).toString());
        } catch (IOException e) {
            // not kept: the next round asks the gate module again
        }
    }
}
