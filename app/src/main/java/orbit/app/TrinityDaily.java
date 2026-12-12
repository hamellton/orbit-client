package orbit.app;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import orbit.config.AccountSettings;
import orbit.config.BotConfig;
import orbit.config.ConfigStore;
import orbit.config.GateCatalog;
import orbit.config.TrinityConfigs;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Trinity Trials once a server day, whatever the account runs (docs/GALAXY-GATES.md §14; the account's setting, the
 * chosen behaviour): after 00:00 server time, when the ship is in the game and in no gate (Galaxy Gates, LoW, EBG — those are waited
 * for, anything else is left), the account switches to its Trinity config, passes the day's free entries and switches back
 * to the config it ran before, the plan (schedule) leading again when nothing was chosen by hand. The state is kept in
 * {@code local/trinity-<account>.properties}: a restart of the program finishes the day the same way.
 */
public final class TrinityDaily {

    private static final Logger LOG = LoggerFactory.getLogger("orbit.app.TrinityDaily");

    /** The server's day (as the site's daily login). */
    static final ZoneId SERVER_ZONE = ZoneId.of("Europe/Berlin");
    /** The window not come this long online on x-1/x-8 out of any gate after the switch: no Trinity on the server. */
    static final long NO_WINDOW_MS = 3 * 60_000L;
    /** At most this long online on the Trinity config (a run is 5–6 min; on Sunday two). */
    static final long LIMIT_MS = 45 * 60_000L;
    static final long TICK_MS = 5_000;

    private static final java.util.Map<String, Boolean> HOLDS = new ConcurrentHashMap<>();
    /** Starters the leveling advisor found ready for Trinity (a Goliath, every laser for credits); kept in the state. */
    private static final java.util.Map<String, Boolean> READY = new ConcurrentHashMap<>();

    /** The leveling folder's Trinity config: a starter's daily run once it is {@link #markReady ready}. */
    static final String LEVELING_CONFIG = "Leveling Trinity";

    private TrinityDaily() {
    }

    /** The account is on its Trinity run now: no other switch of its config (the leveling strategist waits). */
    public static boolean holds(String account) {
        return HOLDS.getOrDefault(account, false);
    }

    /**
     * The leveling advisor saw the starter ready (docs/LEVELING.md «Trinity»): on a config of the leveling folder it runs
     * Trinity every day from now on, without the account's setting. Stays true: a later ship with more slots does not stop it.
     */
    public static void markReady(String account) {
        READY.put(account, true);
    }

    /**
     * What the account did with Trinity: the day passed, or the run with what to go back to.
     *
     * @param ready the starter is ready for Trinity ({@link #markReady})
     */
    record State(String day, boolean running, String before, String beforeChosen, String beforeAccount, String config,
                 boolean ready) {

        static final State NONE = new State("", false, null, null, null, null, false);

        State done(String today) {
            return new State(today, false, null, null, null, null, ready);
        }

        State withReady() {
            return new State(day, running, before, beforeChosen, beforeAccount, config, true);
        }
    }

    /**
     * Watches the account while its sessions run.
     *
     * @param playing  the config running now
     * @param chosen   the config chosen by hand ({@code null} = the plan's), set back as it was after the run
     * @param switchTo the header's live switch (also saved as the account's config)
     */
    static void start(String account, WorldFeed feed, Supplier<String> playing, AtomicReference<String> chosen,
                      Consumer<String> switchTo, AtomicBoolean closed) {
        java.util.Map<String, String> mdc = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofPlatform().daemon().name("trinity-" + account).start(() -> {
            if (mdc != null) {
                org.slf4j.MDC.setContextMap(mdc);
            }
            new Watch(account, feed, playing, chosen, switchTo).loop(closed);
        });
    }

    static final class Watch {
        final String account;
        final WorldFeed feed;
        final Supplier<String> playing;
        final AtomicReference<String> chosen;
        final Consumer<String> switchTo;
        State state;
        long switchedNanos; // the world's clock at the switch: only a window after it counts
        long onlineMs;
        long outOfGateMs;
        String warnedDay = "";

        Watch(String account, WorldFeed feed, Supplier<String> playing, AtomicReference<String> chosen,
              Consumer<String> switchTo) {
            this.account = account;
            this.feed = feed;
            this.playing = playing;
            this.chosen = chosen;
            this.switchTo = switchTo;
            this.state = load(file(account));
            HOLDS.put(account, state.running());
            if (state.ready()) {
                READY.put(account, true);
            }
        }

        void loop(AtomicBoolean closed) {
            if (state.running()) {
                LOG.info("Trinity: continuing the run after a restart (will return to «{}»)", state.before());
            }
            while (!closed.get()) {
                try {
                    // a stage starter's ship is held within a second of the login (the bot must not fly a stage ship)
                    long step = PalladiumStage.holds(account) ? 1_000 : TICK_MS;
                    Thread.sleep(step);
                    tick(LocalDate.now(SERVER_ZONE).toString(), step);
                } catch (InterruptedException e) {
                    return;
                } catch (RuntimeException e) {
                    LOG.warn("Trinity: {}", e.toString());
                }
            }
        }

        boolean online() {
            return feed.sessionStartNanos() != 0 && !feed.loggedOut();
        }

        void tick(String today, long stepMs) {
            setBack(AccountSettings.DEFAULT_FILE);
            WorldSnapshot w = feed.snapshot();
            boolean inGate = GateCatalog.byMap(w.hero().mapId()) != null;
            if (!state.ready() && READY.getOrDefault(account, false)) {
                state = state.withReady();
                save();
                LOG.info("Trinity: Goliath and all lasers for credits — now doing Trinity Trials every day");
            }
            if (state.running()) {
                running(w, inGate, today, stepMs);
                return;
            }
            AccountSettings.Trinity t = settings();
            // the palladium stage: the run on the main ship (shipToMain), only while the stage collects and no Sunday Zeta
            boolean stage = PalladiumStage.holds(account);
            if (!t.on() || today.equals(state.day()) || !online() || inGate
                    || stage && (PalladiumStage.phase(account) != PalladiumStage.Phase.RUN
                    || ZetaSunday.isZetaConfig(playing.get())
                    || LevelWatch.mainHangar(account) == 0)) {
                // a gate (Galaxy Gates, LoW, EBG) is waited for; the stage's travel and switches too; and the main ship's
                // hangar known first (the advisor's first round after a start) — an account set off on the Vengeance (live 2026-12-02)
                return;
            }
            String cfg = config(t, today);
            String now = playing.get();
            if (cfg == null || cfg.equals(now)) {
                state = state.done(today); // no config for it, or the account runs it already
                save();
                return;
            }
            String accountConfig;
            try {
                accountConfig = AccountSettings.load(AccountSettings.DEFAULT_FILE).account(account).config();
            } catch (IOException e) {
                return; // tried again next tick
            }
            state = new State(today, true, now, chosen.get(), accountConfig, cfg, state.ready());
            save();
            HOLDS.put(account, true);
            switchedNanos = w.nanos();
            onlineMs = 0;
            outOfGateMs = 0;
            LOG.info("Trinity: new day — switching «{}» → «{}», will return after the run", now, cfg);
            if (stage) {
                shipToMain(w, false); // held still and the switch asked before the gate module gets the config
            }
            switchTo.accept(cfg);
        }

        private long shipAskedMs;

        /**
         * On the palladium stage the run is the main ship's, not the Nostromo's or the Vengeance's (the chosen
         * setting): the switch to it asked (the site, a re-login); after the run the palladium config's module takes
         * the account back to its collect ship itself (a third ship → the collect one).
         */
        private boolean pausedForShip;

        /**
         * @return true while the ship is a stage ship (the Nostromo, the Vengeance): the bot is held still meanwhile — the
         *         empty Vengeance must not leave 5-2's station, the Nostromo not fly to x-1 (live 2026-12-02 on several accounts)
         */
        boolean shipToMain(WorldSnapshot w, boolean inGate) {
            var runner = feed.runner();
            int main = LevelWatch.mainHangar(account);
            long now = System.currentTimeMillis();
            ShipStep step = shipStep(w.hero().shipType(), inGate, main, now - shipAskedMs,
                    orbit.bot.level.PalladiumKit.bundled());
            if (step == ShipStep.GO) {
                if (pausedForShip && runner != null) {
                    runner.setPaused(false); // on the main ship now: the run goes on
                    pausedForShip = false;
                }
                return false;
            }
            if (step == ShipStep.IN_GATE) {
                return true; // in the arena already: no switch there (it would end the run)
            }
            if (runner != null && !runner.paused()) {
                runner.setPaused(true);
                pausedForShip = true;
            }
            if (step == ShipStep.HOLD || runner == null) {
                return true;
            }
            shipAskedMs = now;
            LOG.info("Trinity: «Palladium» stage — to the main ship (hangar {}), after the run back to palladium", main);
            runner.requestShip(main);
            return true;
        }

        /** What to do with the ship for a stage starter's Trinity. */
        enum ShipStep { GO, IN_GATE, HOLD, ASK }

        /**
         * @param ship        the ship flown now
         * @param mainHangar  the main ship's hangar ({@code 0} not known)
         * @param sinceAskMs  since the switch was last asked
         */
        static ShipStep shipStep(String ship, boolean inGate, int mainHangar, long sinceAskMs,
                                 orbit.bot.level.PalladiumKit.Kit kit) {
            if (kit == null || ship == null || !(ship.equals(kit.ship()) || kit.park().contains(ship))) {
                return ShipStep.GO;
            }
            if (inGate) {
                return ShipStep.IN_GATE;
            }
            return mainHangar == 0 || sinceAskMs < 120_000 ? ShipStep.HOLD : ShipStep.ASK;
        }

        private void running(WorldSnapshot w, boolean inGate, String today, long stepMs) {
            String now = playing.get();
            if (now != null && !now.equals(state.config())) {
                LOG.info("Trinity: config changed to «{}» during the run — not switching back", now);
                finish(today, false);
                return;
            }
            if (!online()) {
                return; // a break or a relogin: the clocks wait
            }
            if (PalladiumStage.holds(account) && shipToMain(w, inGate)) {
                return; // still on a stage ship: held still, the switch asked; the clocks wait
            }
            onlineMs += stepMs;
            if (!inGate && atHome(w)) {
                outOfGateMs += stepMs; // on its x-1/x-8, where the window is asked: the flight there does not count
            }
            WorldSnapshot.Trinity window = w.gates().trinity();
            boolean fresh = window.nanos() != 0 && window.nanos() > switchedNanos;
            if (fresh && !inGate && !anyFree(window)) {
                LOG.info("Trinity: no more free entries today — returning «{}»", state.before());
                finish(today, true);
            } else if (!fresh && outOfGateMs >= NO_WINDOW_MS && onlineMs >= NO_WINDOW_MS) {
                LOG.warn("Trinity: no window within {} min — no Trinity on the server? Returning «{}»", NO_WINDOW_MS / 60_000,
                        state.before());
                finish(today, true);
            } else if (onlineMs >= LIMIT_MS && !inGate) {
                LOG.warn("Trinity: {} min on the Trinity config — enough, returning «{}»", LIMIT_MS / 60_000, state.before());
                finish(today, true);
            }
        }

        /** On the company's x-1 or x-8 (the Trinity gate's maps). */
        static boolean atHome(WorldSnapshot w) {
            var info = orbit.world.maps.MapCatalog.bundled().info(w.hero().mapId());
            String name = info == null ? "" : info.name();
            int faction = w.hero().factionId();
            return faction > 0 && (name.equals(faction + "-1") || name.equals(faction + "-8"));
        }

        static boolean anyFree(WorldSnapshot.Trinity t) {
            return t.free() || t.offered().stream().anyMatch(o -> "1".equals(o[1]));
        }

        private void finish(String today, boolean back) {
            State was = state;
            state = state.done(today);
            save();
            HOLDS.put(account, false);
            if (!back || was.before() == null) {
                return;
            }
            switchTo.accept(was.before());
            chosen.set(was.beforeChosen()); // null: the plan (schedule) leads again
            toSetBack = was;
            setBack(AccountSettings.DEFAULT_FILE);
        }

        /** The run whose config is not yet set back in the account settings ({@code null} none): tried again every tick. */
        State toSetBack;
        private boolean setBackTold;

        /**
         * The account's saved config as it was before the run. The live switch back saved the config played before, the
         * one saved then may be another; a config chosen by hand since is kept.
         */
        void setBack(java.nio.file.Path file) {
            State was = toSetBack;
            if (was == null) {
                return;
            }
            try {
                AccountSettings.update(file, all -> {
                    String saved = all.account(account).config();
                    return was.config().equals(saved) || was.before().equals(saved)
                            ? all.with(account, all.account(account).withConfig(was.beforeAccount())) : all;
                });
                toSetBack = null;
                setBackTold = false;
            } catch (IOException | RuntimeException e) {
                if (!setBackTold) {
                    setBackTold = true;
                    LOG.warn("Trinity: cannot return the account config to the settings ({}) — trying again", e.getMessage());
                }
            }
        }

        /** The account's setting; a ready starter on a leveling config runs {@link #LEVELING_CONFIG} without it. */
        AccountSettings.Trinity settings() {
            AccountSettings.Trinity t;
            try {
                t = AccountSettings.load(AccountSettings.DEFAULT_FILE).account(account).trinityRun();
            } catch (IOException | RuntimeException e) {
                t = AccountSettings.Trinity.OFF;
            }
            if (!t.on() && state.ready() && leveling(playing.get())) {
                return new AccountSettings.Trinity(true, LEVELING_CONFIG);
            }
            return t;
        }

        boolean leveling(String cfg) {
            return cfg != null && ConfigStore.LEVELING_FOLDER.equals(ConfigStore.openDefault().folderOf(cfg));
        }

        /** The config to run, checked; the user's own one that no longer fits gives way to the program's. */
        String config(AccountSettings.Trinity t, String today) {
            ConfigStore store = ConfigStore.openDefault();
            String name = t.configName();
            String problem = problem(store, name);
            if (problem == null) {
                return name;
            }
            String fallback = AccountSettings.Trinity.DEFAULT_CONFIG;
            boolean fallbackFits = !name.equals(fallback) && problem(store, fallback) == null;
            if (!today.equals(warnedDay)) {
                warnedDay = today;
                LOG.warn("Trinity: config «{}» not for Trinity ({}){}", name, problem,
                        fallbackFits ? " — taking «" + fallback + "»" : " — not doing today");
            }
            return fallbackFits ? fallback : null;
        }

        private void save() {
            store(file(account), state);
        }
    }

    static String problem(ConfigStore store, String name) {
        if (name == null || !store.exists(name)) {
            return "no such config";
        }
        try {
            BotConfig c = store.load(name);
            return TrinityConfigs.problem(c);
        } catch (IOException e) {
            return "cannot be read: " + e.getMessage();
        }
    }

    static Path file(String account) {
        return Path.of("local", "trinity-" + account.replaceAll("[^\\w.@-]", "_") + ".properties");
    }

    static State load(Path f) {
        if (!Files.isRegularFile(f)) {
            return State.NONE;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return State.NONE;
        }
        return new State(p.getProperty("day", ""), Boolean.parseBoolean(p.getProperty("running", "false")),
                blank(p.getProperty("before")), blank(p.getProperty("beforeChosen")), blank(p.getProperty("beforeAccount")),
                blank(p.getProperty("config")), Boolean.parseBoolean(p.getProperty("ready", "false")));
    }

    static void store(Path f, State s) {
        Properties p = new Properties();
        p.setProperty("day", s.day());
        p.setProperty("running", Boolean.toString(s.running()));
        put(p, "before", s.before());
        put(p, "beforeChosen", s.beforeChosen());
        put(p, "beforeAccount", s.beforeAccount());
        put(p, "config", s.config());
        if (s.ready()) {
            p.setProperty("ready", "true");
        }
        try {
            Files.createDirectories(f.getParent());
            try (OutputStream out = Files.newOutputStream(f)) {
                p.store(out, "the daily Trinity Trials run (TrinityDaily)");
            }
        } catch (IOException e) {
            LOG.warn("Trinity: did not save {} ({})", f.getFileName(), e.getMessage());
        }
    }

    private static void put(Properties p, String key, String value) {
        if (value != null) {
            p.setProperty(key, value);
        }
    }

    private static String blank(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
