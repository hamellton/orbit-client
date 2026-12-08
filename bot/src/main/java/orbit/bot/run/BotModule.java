package orbit.bot.run;

/**
 * A module the bot runs (kill, Cubikon camp, gates…). {@link BotRunner} calls {@link #tick} about ten
 * times a second while the hero is alive, on the module's map and not busy with safety (repair,
 * escape); the module owns the navigator meanwhile.
 */
public interface BotModule {

    /** Short status for the window, in Russian. */
    String status();

    /** The map the module works on; the runner flies there first. 0 = wherever the hero is. */
    int workingMap();

    void tick();

    /**
     * Called every tick while the hero is alive, also when safety steers or the bot travels: watch the
     * world (e.g. remember a Cubikon dying while the ship repairs at a portal).
     */
    /**
     * The module's work is over and the account should log out (the galaxy gate's EBG: the runs done or no CPU left,
     * fly to the base and log out): the reason, {@code null} while it works on.
     */
    default String stopRequest() {
        return null;
    }

    /**
     * A rest the module asks for (LoW's helpers: out of the game till the leader gathers the group again): the account logs
     * out once the fight is over and logs in again when {@code wake} says so or {@code maxMs} have passed; {@code null}
     * while the module works on.
     */
    default Rest restRequest() {
        return null;
    }

    /** @param wake true when the rest is over (checked every second while out of the game) */
    record Rest(String reason, java.util.function.BooleanSupplier wake, long maxMs) {
    }

    default void observe() {
    }

    /** Safety took over or the module is being replaced: drop targets and plans. */
    /** The HP share of the module's target ({@code -1} none or unknown). */
    default double targetHp() {
        return -1;
    }

    /**
     * Whether a fast loss of hull sends the ship to the repair before the config's threshold (ours, live 2026-11-13);
     * false — the common way, only below the threshold (the Mimesis: a Reflector's cloud takes 4 % a second through the
     * shield, the fights were broken off every 15–20 s).
     */
    default boolean earlyRepair() {
        return true;
    }

    /** The repair is the module's own this tick (a galaxy gate: round the target); false — {@link Safety}'s way. */
    default boolean repairTick() {
        return false;
    }

    default void pause() {
    }

    /**
     * The user's pause is over: the plan from before it goes on at once; only the movement is asked again (the ship
     * may have been flown elsewhere by clicks meanwhile).
     */
    default void resumed() {
    }

    /**
     * Uridium the jump CPU may spend today on the way to {@link #workingMap} when no voucher is left;
     * {@code -1} = no CPU jumps, portals only.
     */
    default int jumpUridiumPerDay() {
        return -1;
    }

    /** Circles {x, y, r} the module wants flown round now, besides the offenders' (e.g. a camped spawn while waiting). */
    default java.util.List<double[]> avoidCircles() {
        return java.util.List.of();
    }

    /** The module's own way with a full hold ({@code null}: the config's full-hold setting). */
    default CargoPlan cargoPlan(orbit.config.BotConfig c) {
        return null;
    }

    /**
     * Another ship wanted now: the website hangar to switch to ({@code 0} = none) — the bot logs out, the app
     * switches the hangar and logs in again. {@code active} is the hangar in use ({@code 0} not known yet).
     */
    default int hangarWanted(int active, orbit.world.WorldSnapshot w) {
        return 0;
    }

    /** The same right after the ship was destroyed (the kill screen): switch instead of reviving. */
    default int hangarOnDeath(int active, orbit.world.WorldSnapshot w) {
        return 0;
    }

    /** Log out at a portal for a hangar switch (true), or where the ship is (false). */
    /**
     * The ship change logs out at the own base (its HQ station), never at a portal ({@code modules.palladium.changeAtBase},
     * the leveling mode's palladium config only): a logout by a portal that hung left the ship in space and the site would
     * not switch an undocked ship (live 2026-12-05, two accounts after Trinity).
     */
    default boolean hangarAtBase() {
        return false;
    }

    default boolean hangarAtPortal() {
        return true;
    }

    /** A pet mode ({@code PetGearTypeModule} number) the module wants now over the config's, -1 for none. */
    default int petGear() {
        return -1;
    }

    /** Whether the pet should be out now: {@code null} = as the config says, false = keep it in. */
    default Boolean petOut() {
        return null;
    }

    /** The NPC the module fights now, 0 for none. */
    default int fightTarget() {
        return 0;
    }

    /**
     * True while the module's fight must not be left for players' circles (the behemoth among a train, as a common
     * behemoth cycle does: their attacks are ignored); the runner's keeping off offenders waits.
     */
    default boolean holdsGround() {
        return false;
    }

    /**
     * The config's «to the targets through the offenders' circles» (off by default): players' circles neither bar a
     * target nor bend the way to it, and while a target is fought the ship is not pushed out of them. Repair and fleeing
     * stay as set (unlike a RUSH target). Other companies' stations are still kept off.
     */
    default boolean throughOffenders() {
        return false;
    }

    /**
     * The config's «back out of an offender's circle straight away from him and go straight back to work» (off by
     * default, as at the behemoth's wait point): instead of the nearest point beyond all circles, straight away from the
     * offender, sliding along the map's edge when that way runs into it.
     */
    default boolean backOffStraight() {
        return false;
    }

    /**
     * The config's «only the offenders in sight, where they are now» (off by default): as at the behemoth's wait point,
     * a remembered player out of sight leaves no circle where he was seen last (by default it stays 20 s).
     */
    default boolean offendersInSightOnly() {
        return false;
    }

    /**
     * True while the module rushes a target flagged {@code RUSH}: the runner leaves no repair, flight or keeping off
     * offenders to it till the target is dead (never leave while the invoke lives).
     */
    default boolean rushing() {
        return false;
    }

    /**
     * A quiet moment for a planned new login (a periodic refresh): nothing under way and nothing due within a few
     * minutes. By default when not {@link #busy()}.
     */
    default boolean calm() {
        return !busy();
    }

    /**
     * Nothing under way and nothing due for {@code ms}: a window for a trip away (a new cloaking CPU at the base). By
     * default {@link #calm()}.
     */
    default boolean freeFor(long ms) {
        return calm();
    }

    /** Each tick while the runner flies the ship to the module's map (between maps). */
    default void travelling() {
    }

    /** A new cloaking CPU when the fitted one is empty ({@link CloakCare}), {@code null} = not wanted. */
    default CloakPlan cloakPlan() {
        return null;
    }

    /** A new login of the game connection, for modules that need one (the gates: a new login after each one). */
    default void useRefresh(Runnable refresh) {
    }

    /** The pet without lasers: taken off on the site at the base in a free window ({@link CloakCare}). */
    default boolean petLasersOff() {
        return false;
    }

    /** True when it is a bad moment to leave (e.g. a boss almost dead). */
    default boolean busy() {
        return false;
    }

    /**
     * An NPC number the pet's enemy locator should look for now instead of the config's mode (a quest's NPC), 0 for
     * none: the config's pet mode goes on.
     */
    default int petLocator() {
        return 0;
    }
}
