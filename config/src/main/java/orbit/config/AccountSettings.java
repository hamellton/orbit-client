package orbit.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.TreeMap;

/**
 * Which config each account runs and its timetable ({@code local/accounts.json}). Nothing secret
 * here: credentials stay in the vault, accounts are named as there.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AccountSettings(Map<String, Entry> accounts) {

    public static final Path DEFAULT_FILE = Path.of("local", "accounts.json");

    public AccountSettings {
        accounts = accounts == null ? Map.of() : BotConfig.sorted(accounts);
    }

    /**
     * Trinity Trials once a server day (docs/GALAXY-GATES.md §14): with {@code on} the bot leaves its config for
     * {@code config} (none = the program's «Galaxy Gates Trinity»), passes the day's free entries and goes back.
     */
    public record Trinity(boolean on, String config) {

        public static final Trinity OFF = new Trinity(false, null);
        /** The program's own config for it (folder «Default»). */
        public static final String DEFAULT_CONFIG = "Galaxy Gates Trinity";

        public Trinity {
            config = config == null || config.isBlank() || config.equals(DEFAULT_CONFIG) ? null : config;
        }

        /** The config to run it with. */
        public String configName() {
            return config == null ? DEFAULT_CONFIG : config;
        }
    }

    /**
     * @param config    the config when no timetable is on (or between its windows, if {@code schedule} is off)
     * @param hangars   the account's ships as the site listed them at the last login (shown when picking ships)
     * @param palladium the ships of the two-ship palladium sale, {@code null} = not chosen
     * @param clickHoldMs how long the ship stays where a click on the map sent it before the bot goes on, {@code null}
     *                  = {@link #DEFAULT_CLICK_HOLD_MS}
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Entry(String config, Schedule schedule, java.util.List<Ship> hangars, PalladiumShips palladium,
                        Integer clickHoldMs, Integer serviceShipId, Integer startShipId, Boolean calendar,
                        Trinity trinity) {

        /** One second by default. */
        public static final int DEFAULT_CLICK_HOLD_MS = 1_000;

        public Entry {
            schedule = schedule == null ? Schedule.OFF : schedule;
            hangars = hangars == null || hangars.isEmpty() ? null : java.util.List.copyOf(hangars);
            clickHoldMs = clickHoldMs == null || clickHoldMs == DEFAULT_CLICK_HOLD_MS ? null : Math.max(0, clickHoldMs);
            serviceShipId = serviceShipId == null || serviceShipId <= 0 ? null : serviceShipId;
            startShipId = startShipId == null || startShipId <= 0 ? null : startShipId;
            calendar = calendar == null || calendar ? null : Boolean.FALSE; // on by default: only «off» is stored
            trinity = trinity == null || trinity.equals(Trinity.OFF) ? null : trinity;
        }

        public Entry(String config, Schedule schedule, java.util.List<Ship> hangars, PalladiumShips palladium,
                     Integer clickHoldMs, Integer serviceShipId, Integer startShipId, Boolean calendar) {
            this(config, schedule, hangars, palladium, clickHoldMs, serviceShipId, startShipId, calendar, null);
        }

        public Entry(String config, Schedule schedule, java.util.List<Ship> hangars, PalladiumShips palladium,
                     Integer clickHoldMs, Integer serviceShipId, Integer startShipId) {
            this(config, schedule, hangars, palladium, clickHoldMs, serviceShipId, startShipId, null);
        }

        public Entry(String config, Schedule schedule, java.util.List<Ship> hangars, PalladiumShips palladium,
                     Integer clickHoldMs, Integer serviceShipId) {
            this(config, schedule, hangars, palladium, clickHoldMs, serviceShipId, null);
        }

        public Entry(String config, Schedule schedule, java.util.List<Ship> hangars, PalladiumShips palladium,
                     Integer clickHoldMs) {
            this(config, schedule, hangars, palladium, clickHoldMs, null);
        }

        public Entry(String config, Schedule schedule, java.util.List<Ship> hangars, PalladiumShips palladium) {
            this(config, schedule, hangars, palladium, null, null);
        }

        public Entry(String config, Schedule schedule) {
            this(config, schedule, null, null, null, null);
        }

        public Entry withConfig(String c) {
            return new Entry(c, schedule, hangars, palladium, clickHoldMs, serviceShipId, startShipId, calendar, trinity);
        }

        public Entry withSchedule(Schedule s) {
            return new Entry(config, s, hangars, palladium, clickHoldMs, serviceShipId, startShipId, calendar, trinity);
        }

        public Entry withHangars(java.util.List<Ship> list) {
            return new Entry(config, schedule, list, palladium, clickHoldMs, serviceShipId, startShipId, calendar, trinity);
        }

        public Entry withPalladium(PalladiumShips p) {
            return new Entry(config, schedule, hangars, p, clickHoldMs, serviceShipId, startShipId, calendar, trinity);
        }

        public Entry withClickHold(int ms) {
            return new Entry(config, schedule, hangars, palladium, ms, serviceShipId, startShipId, calendar, trinity);
        }

        /**
         * The ship for the Skylab and the enrichment (Skylab transports are best sent to the Citadel);
         * {@code 0} = none.
         */
        public Entry withServiceShip(int hangar) {
            return new Entry(config, schedule, hangars, palladium, clickHoldMs, hangar, startShipId, calendar, trinity);
        }

        /**
         * The ship the account starts on: at the first login of a run the bot makes it the site's active ship (a logout,
         * the switch on the site, a login) — in every mode but the two-ship palladium, whose collect ship rules there
         *; {@code 0} = the ship active on the site.
         */
        public Entry withStartShip(int hangar) {
            return new Entry(config, schedule, hangars, palladium, clickHoldMs, serviceShipId, hangar, calendar, trinity);
        }

        /** Whether the bot claims the daily login calendar's reward on the site (on by default). */
        public Entry withCalendar(boolean on) {
            return new Entry(config, schedule, hangars, palladium, clickHoldMs, serviceShipId, startShipId, on, trinity);
        }

        /** The daily Trinity Trials run (docs/GALAXY-GATES.md §14); {@code null} = off. */
        public Entry withTrinity(Trinity t) {
            return new Entry(config, schedule, hangars, palladium, clickHoldMs, serviceShipId, startShipId, calendar, t);
        }

        /** The daily Trinity Trials run, {@link Trinity#OFF} when not set. */
        public Trinity trinityRun() {
            return trinity == null ? Trinity.OFF : trinity;
        }

        /** The daily login calendar is claimed once a server day. */
        public boolean claimsCalendar() {
            return calendar == null || calendar;
        }

        /** The start ship's hangar, {@code 0} none. */
        public int startShip() {
            return startShipId == null ? 0 : startShipId;
        }

        /** The service ship's hangar, {@code 0} none. */
        public int serviceShip() {
            return serviceShipId == null ? 0 : serviceShipId;
        }

        /** The wait after a click on the map, ms. */
        public int clickHold() {
            return clickHoldMs == null ? DEFAULT_CLICK_HOLD_MS : clickHoldMs;
        }

        /** The ships known from the site ({@code []} until the first login reads them). */
        public java.util.List<Ship> ships() {
            return hangars == null ? java.util.List.of() : hangars;
        }

        /** The config to run now: the timetable's if it is on, else the account's own; {@code null} = offline. */
        public Schedule.Decision decide(java.time.LocalDateTime now, long seed) {
            if (!schedule.enabled()) {
                return new Schedule.Decision(config, null);
            }
            return schedule.at(now, seed);
        }
    }

    /**
     * One hangar of the account: the site's id, its ship ({@code ship_goliath}…) and the design when the site says
     * it ({@code null} otherwise).
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Ship(int id, String ship, String design) {

        /** «Goliath», «G-Champion»: the ship's name; the site's {@code goliath_design_goliath-razer} → «Goliath». */
        public String shipName() {
            String s = ship == null ? "" : ship;
            int d = s.indexOf("_design_");
            return prettyName(d < 0 ? s : s.substring(0, d));
        }

        /** «Razer» for {@code goliath_design_goliath-razer} (the site names the design in the ship's id), or "". */
        public String designName() {
            if (design != null && !design.isBlank()) {
                return prettyName(design.replaceFirst("^design_", ""));
            }
            String s = ship == null ? "" : ship;
            int d = s.indexOf("_design_");
            if (d < 0) {
                return "";
            }
            String base = s.substring(0, d).replaceFirst("^ship_", "");
            String des = s.substring(d + "_design_".length());
            return prettyName(des.startsWith(base + "-") ? des.substring(base.length() + 1) : des);
        }

        /** «Goliath (Razer)» or «Goliath». */
        public String label() {
            if (ship == null || ship.isBlank()) {
                return "ship ?";
            }
            String d = designName();
            return shipName() + (d.isEmpty() ? "" : " (" + d + ")");
        }

        static String prettyName(String lootId) {
            if (lootId == null || lootId.isBlank()) {
                return "?";
            }
            String s = lootId.replaceFirst("^(ship|design)_", "").replace('_', ' ');
            StringBuilder b = new StringBuilder(s.length());
            boolean up = true;
            for (char ch : s.toCharArray()) {
                b.append(up ? Character.toUpperCase(ch) : ch);
                up = ch == ' ' || ch == '-';
            }
            return b.toString();
        }
    }

    /** The two-ship palladium sale: the ship that collects on 5-3 and the one parked at 5-2's trader. */
    public record PalladiumShips(int collect, int sell) {

        public boolean usable() {
            return collect > 0 && sell > 0 && collect != sell;
        }
    }

    /** {@code main@ru5} without its own entry takes the one of {@code main}. */
    public Entry account(String name) {
        Entry e = accounts.get(name);
        if (e == null && name.contains("@")) {
            e = accounts.get(name.substring(0, name.indexOf('@')));
        }
        return e != null ? e : new Entry(null, null);
    }

    public AccountSettings with(String name, Entry entry) {
        Map<String, Entry> m = new TreeMap<>(accounts);
        if (entry == null) {
            m.remove(name);
        } else {
            m.put(name, entry);
        }
        return new AccountSettings(m);
    }

    /**
     * The program's accounts share the file: read by many at once, replaced by one while nobody in the program reads it.
     * Windows refuses to replace a file someone has open — an account's config was not set back after its Trinity run
     * because another one was reading, and the next restart started it on the Trinity config.
     */
    private static final java.util.concurrent.locks.ReentrantReadWriteLock LOCK =
            new java.util.concurrent.locks.ReentrantReadWriteLock();
    /** Held by another program (an antivirus, an indexer): tried again this many times, this far apart. */
    static final int REPLACE_TRIES = 20;
    static final long REPLACE_GAP_MS = 50;

    public static AccountSettings load(Path file) throws IOException {
        LOCK.readLock().lock();
        try {
            if (!Files.exists(file)) {
                return new AccountSettings(null);
            }
            return Json.MAPPER.readValue(file.toFile(), AccountSettings.class);
        } finally {
            LOCK.readLock().unlock();
        }
    }

    public void save(Path file) throws IOException {
        LOCK.writeLock().lock();
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Json.MAPPER.writeValue(tmp.toFile(), this);
            replace(() -> {
                try {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            });
        } finally {
            LOCK.writeLock().unlock();
        }
    }

    /**
     * Reads the file, changes it and writes it back as one step: no other account's change made in between is lost.
     * Nothing is written when {@code change} returns what it was given.
     */
    public static void update(Path file, java.util.function.UnaryOperator<AccountSettings> change) throws IOException {
        LOCK.writeLock().lock();
        try {
            AccountSettings was = load(file);
            AccountSettings next = change.apply(was);
            if (!next.equals(was)) {
                next.save(file);
            }
        } finally {
            LOCK.writeLock().unlock();
        }
    }

    /** One try to put the new file in the old one's place. */
    interface Replace {
        void run() throws IOException;
    }

    static void replace(Replace move) throws IOException {
        for (int i = 1; ; i++) {
            try {
                move.run();
                return;
            } catch (java.nio.file.FileSystemException e) {
                if (i >= REPLACE_TRIES) {
                    throw e;
                }
                try {
                    Thread.sleep(REPLACE_GAP_MS);
                } catch (InterruptedException stop) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }
}
