package orbit.app;

import orbit.app.gui.MinimapBackgrounds;
import orbit.auth.proxy.ProxyRoute;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import orbit.app.gui.MainWindow;
import orbit.auth.AccountLogin;
import orbit.auth.AuthClient;
import orbit.auth.AuthException;
import orbit.auth.GameSession;
import orbit.auth.HttpSession;
import orbit.auth.MapServers;
import orbit.game.ClientProfile;
import orbit.game.ConnectionSettings;
import orbit.game.GameCheck;
import orbit.game.GameConnection;
import orbit.game.GameListener;
import orbit.game.SessionSource;
import orbit.game.StartupSequence;
import orbit.net.Recording;
import orbit.protocol.Packet;
import orbit.protocol.PacketCodec;
import orbit.secrets.MasterPassword;
import orbit.secrets.Vault;
import orbit.secrets.VaultException;
import orbit.secrets.VaultTool;
import orbit.sniffer.PacketTap;
import orbit.sniffer.SnifferMain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The bot application.
 *
 * <pre>
 *   orbit bot --account main [--account second …] [--config CUBIKON] [--minutes 30] [--headless] [--profile local/client-profile.json]
 *             [--vault local/vault.bin]   # runs the config's module (or the account's config); --minutes: then log out
 *             [--fly 105/65]   # development: fly to a point of the current map once in game
 *             [--go "3-3;3-1:188/125"] # development: travel through portals, legs separated by ';'
 *             [--repair-free [--faction 3]]  # development: take a free repair on the kill screen
 *             [--hunt 1:[ kristallin ]]      # development: after --go, kill NPCs (name part) and pick up boxes
 *             [--then "3-6:20/20"] [--logout] [--repair-at portal]  # then fly on, log out; repair choice
 *   orbit observe [--port 1080] [--direct IP:6001-6007] [--out recordings]   # watch the official client
 *   orbit replay recordings/session-….dorec [--speed 2]
 *   orbit render recordings/session-….dorec --at 30 [--out minimap.png]   # minimap at second 30 as PNG
 *   orbit configs                                                          # config, account and timetable window
 * </pre>
 * With a config the bot runs its module ({@link orbit.bot.run.BotRunner}); closing the window or the end of
 * {@code --minutes} makes it fly to a portal and log out.
 */
public final class OrbitMain {

    private static final Logger log = LoggerFactory.getLogger(OrbitMain.class);
    /** How often the headless mode writes the world summary. */
    private static final long HEADLESS_SUMMARY_MS = 30_000;

    private OrbitMain() {
    }

    public static void main(String[] args) throws Exception {
        // a dark macOS title bar; read when AWT starts, so before any window
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");
        System.setProperty("apple.awt.application.name", orbit.app.gui.AppIcon.NAME); // the menu bar's name on macOS
        WorldFeed.learnNpcMaps = true; // the NPCs met are remembered by map (local/npc-maps.json)
        orbit.bot.mod.FightLog.enable(); // temporary: each fight in the log and local/fight-log.csv
        orbit.bot.mod.Threats.keepOnDisk(); // the NPC kinds that attack on sight (local/npc-aggressive.json)
        orbit.bot.mod.AbilityUse.keepOnDisk(); // EMP-01 and ISH-01 spent per pilot (local/ability-use.json)
        // portals the data lacks, learned by jumping (5-2 → 5-1)
        orbit.world.maps.MapCatalog.bundled().useLearned(orbit.world.maps.MapCatalog.LEARNED);
        if (args.length == 0 || args[0].equals("manager") || args[0].equals("bot")) {
            // the bot updates itself after a game patch and to a newer release (docs/UPDATE.md)
            orbit.app.update.Updater.start(Arrays.asList(args));
        }
        if (args.length == 0) {
            manager(Options.parse(List.of()));
            return;
        }
        List<String> rest = Arrays.asList(args).subList(1, args.length);
        Options o = Options.parse(rest);
        switch (args[0]) {
            case "bot" -> bot(o);
            case "observe" -> observe(o);
            case "replay" -> replay(o);
            case "render" -> render(o);
            case "configs" -> configs();
            case "proxy-check" -> proxyCheck(o);
            case "manager" -> manager(o);
            default -> usage();
        }
    }

    private static void usage() {
        System.err.println("""
                Modes:
                  orbit                                    accounts window: add, proxy, start and stop
                  orbit bot --account <name> [--account <name2> …] [--config <config>] [--minutes N] [--headless]
                                                           the bot logs in and works by the config (N minutes, then logs out)
                  orbit observe [--direct IP:ports]        bot window over the official client's traffic (through the sniffer)
                  orbit replay <recording.dorec> [--speed N]  replay a sniffer recording
                  orbit render <recording.dorec> --at <sec> [--out file.png]  minimap at a moment of the recording
                  orbit configs                            configs, accounts and schedule window
                  orbit proxy-check --account <name> […]   check the accounts' proxies (without logging in)""");
        System.exit(2);
    }

    // ---- proxy-check ----

    /** Each account's proxy: reaches the game's site? which public IP? No website login. */
    private static void proxyCheck(Options o) throws Exception {
        if (o.accounts.isEmpty()) {
            System.err.println("Specify an account: --account <name> (proxy is set by: vault set-proxy <name>)");
            System.exit(2);
        }
        Vault vault;
        try {
            vault = MasterPassword.open(o.vault);
        } catch (VaultException e) {
            System.err.println("Vault: " + e.getMessage());
            System.exit(1);
            return;
        }
        int failed = 0;
        for (String account : o.accounts) {
            orbit.secrets.Account a = vault.get(loginOf(account));
            if (a == null) {
                System.out.println(account + ": not in the vault");
                failed++;
                continue;
            }
            orbit.secrets.ProxySpec spec;
            try {
                spec = a.proxySpec();
            } catch (IllegalArgumentException e) {
                System.out.println(account + ": proxy cannot be parsed — " + e.getMessage());
                failed++;
                continue;
            }
            if (spec.direct()) {
                System.out.println(account + ": no proxy (direct)");
                continue;
            }
            try (ProxyRoute route = ProxyRoute.of(spec)) {
                System.out.println(account + ": " + route.check().describe());
            } catch (java.io.IOException e) {
                System.out.println(account + ": " + spec.describe() + " — error: " + e.getMessage());
                failed++;
            }
        }
        System.exit(failed == 0 ? 0 : 1);
    }

    // ---- manager ----

    /**
     * The account manager: the master password in a window, then the accounts — add, edit, proxy check,
     * start and stop each or all — with a tab per started account and the All tab.
     */
    private static void manager(Options o) throws Exception {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("The accounts window is unavailable without a screen — use orbit bot --headless");
            System.exit(2);
        }
        Vault vault = orbit.app.gui.VaultDialog.open(o.vault);
        if (vault == null) {
            System.exit(0);
            return;
        }
        ClientProfile profile = Files.exists(o.profile) ? ClientProfile.load(o.profile) : ClientProfile.minimal();
        if (profile.windowSettings() == null) {
            log.warn("Client profile {} not found — window layout and keys will not be sent", o.profile);
        }
        CountDownLatch closed = new CountDownLatch(1);
        // orbit manager --account a --account b: these start at once (a restart on a server without anybody at it)
        orbit.app.gui.ManagerWindow.open(vault, name -> new AccountRunner(name, vault, profile), closed::countDown,
                o.accounts());
        closed.await();
        System.exit(0);
    }

    // ---- configs ----

    private static void configs() throws InterruptedException {
        CountDownLatch closed = new CountDownLatch(1);
        orbit.app.gui.config.ConfigWindow.open(orbit.config.ConfigStore.openDefault(),
                orbit.config.AccountSettings.DEFAULT_FILE, closed::countDown);
        closed.await();
        System.exit(0);
    }

    // ---- bot ----

    private static void bot(Options o) throws Exception {
        if (o.account == null) {
            System.err.println("Specify the account: --account <name> (vault add <name>)");
            System.exit(2);
        }
        boolean devScenario = o.fly != null || o.go != null || o.hunt != null || o.then != null || o.logout
                || o.repairFree || o.repairAt != null;
        if (!devScenario && o.config != null) {
            loadConfig(o.config, true); // a broken --config stops here, before the password is asked
        }
        Vault vault;
        try {
            vault = MasterPassword.open(o.vault);
        } catch (VaultException e) {
            System.err.println("Vault: " + e.getMessage());
            System.exit(1);
            return;
        }
        ClientProfile profile = Files.exists(o.profile) ? ClientProfile.load(o.profile) : ClientProfile.minimal();
        if (profile.windowSettings() == null) {
            log.warn("Client profile {} not found — window layout and keys will not be sent "
                    + "(create it: client-profile recordings).", o.profile);
        }
        // one account with a config or a timetable runs like several: the same window, a config switch
        if (!devScenario && (o.accounts.size() > 1 || hasPlan(o, o.account))) {
            many(o, vault, profile);
            return;
        }
        Rig rig = rig(o.account, vault);
        WorldFeed feed = rig.feed();
        AuthClient auth = rig.auth();
        GameListener listener = rig.listener();
        SessionSource source = rig.source();
        if (!devScenario && hasPlan(o, o.account)) {
            org.slf4j.MDC.put("account", o.account);
            Sessions run = sessions(o, o.account, rig, profile, 0, () -> System.exit(0));
            runUntilClosed(feed, o.headless, run.close(), run.thread());
            run.close().run();
            run.thread().join(5_000);
            System.exit(0); // the window's threads would keep the program alive
            return;
        }
        GameConnection conn = new GameConnection(source, listener, ConnectionSettings.defaults(rig.route().connector()),
                StartupSequence.clientLike(profile));
        Thread runner = Thread.ofPlatform().name("game").start(conn::run);
        Runtime.getRuntime().addShutdownHook(new Thread(conn::close));
        if (o.fly != null) {
            startFlightTest(feed, conn, o.fly);
        }
        if (o.go != null || o.hunt != null || o.then != null || o.logout) {
            startTravelTest(feed, conn, o.go, o.hunt, o.then, o.logout, profile);
        }
        if (o.repairFree || o.repairAt != null) {
            startFreeRepair(feed, conn, o.faction, o.repairAt);
        }
        runUntilClosed(feed, o.headless, conn::close, runner);
    }

    /** One account's web login, game feed and listener. */
    record Rig(WorldFeed feed, AuthClient auth, SessionSource source, GameListener listener, ProxyRoute route) {
    }

    /** The vault name of {@code main@ru5}: {@code main}. */
    static String loginOf(String account) {
        int at = account.indexOf('@');
        return at < 0 ? account : account.substring(0, at);
    }

    /** The config lies in the leveling folder (docs/LEVELING.md). */
    static boolean levelingConfig(String cfg) {
        return cfg != null && orbit.config.ConfigStore.LEVELING_FOLDER.equals(orbit.config.ConfigStore.openDefault().folderOf(cfg));
    }

    /** The server of {@code main@ru5}: {@code ru5}; {@code null} = the account's default. */
    static String serverOf(String account) {
        int at = account.indexOf('@');
        return at < 0 ? null : account.substring(at + 1).strip().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * @param account a vault name, or {@code name@server} for another server of the same login
     *                ({@code main@ru5}); logs, tabs, stop files and the Accounts list use the whole string
     */
    private static Rig rig(String account, Vault vault) throws AuthException {
        return rig(account, vault, new WorldFeed("bot, " + account, account));
    }

    /** The same with a feed that outlives one start (the manager keeps an account's tab across restarts). */
    static Rig rig(String account, Vault vault, WorldFeed feed) throws AuthException {
        ProxyRoute route = route(account, vault);
        AuthClient auth = new AuthClient(new HttpSession("", route.httpProxy()), AuthClient.Endpoints.production());
        AccountLogin login = new AccountLogin(auth, vault, loginOf(account), serverOf(account));
        feed.setServer(login.server());
        feed.setProxy(route::describe, !route.direct(), route.selector());
        MinimapBackgrounds.knownWay(route.selector(), !route.direct());
        GameListener listener = new GameListener() {
            @Override
            public void onPacket(Packet p) {
                feed.onPacket(p, System.nanoTime());
            }

            @Override
            public void onSent(Packet p) {
                feed.onSent(p, System.nanoTime());
            }

            @Override
            public void onState(State state, String reason) {
                feed.setState(reason);
                orbit.app.update.Updater.inGame(account, state == State.ONLINE || state == State.DEAD);
                if (state == State.RECONNECTING) {
                    feed.setLinkLost(true);
                } else if (state == State.ONLINE || state == State.DEAD || state == State.STOPPED) {
                    feed.setLinkLost(false);
                }
                log.info("State: {} — {}", state, reason);
            }
        };
        SessionSource source = new SessionSource() {
            @Override
            public GameSession fresh() throws AuthException {
                route.verify(); // a dead proxy means no login, never a direct one
                noteIp(account, route, feed);
                return login.login();
            }

            @Override
            public MapServers.Address serverForMap(GameSession s, int mapId) throws AuthException {
                return auth.serverForMap(s, mapId);
            }
        };
        return new Rig(feed, auth, source, listener, route);
    }

    /**
     * Remembers the IP and country the proxy showed before a login; a country other than last time is told in the log
     * and the window (docs/PLAN.md, proxies and accounts: an account's IP must not jump between countries). The
     * login goes on.
     */
    static void noteIp(String account, ProxyRoute route, WorldFeed feed) {
        if (route.direct() || route.externalIp() == null) {
            return;
        }
        String before = IpHistory.shared().record(account, route.externalIp(), route.country());
        if (before != null) {
            String why = "IP country changed: was " + before + ", now " + route.country() + " (IP " + route.externalIp()
                    + ") — check the proxy";
            log.warn("Proxy: {}", why);
            feed.warn(why);
        }
    }

    /**
     * The account's proxy from the vault: its website requests, game sockets and its map's pictures all go
     * through it.
     */
    private static ProxyRoute route(String account, Vault vault) throws AuthException {
        orbit.secrets.Account a = vault.get(loginOf(account));
        orbit.secrets.ProxySpec spec;
        try {
            spec = a == null ? orbit.secrets.ProxySpec.DIRECT : a.proxySpec();
        } catch (IllegalArgumentException e) {
            throw new AuthException(AuthException.Reason.PROXY_REJECTED,
                    "Wrong proxy: " + e.getMessage());
        }
        if (spec.direct()) {
            return ProxyRoute.none();
        }
        try {
            ProxyRoute route = ProxyRoute.of(spec);
            log.info("Account «{}»: {}", account, spec.describe());
            return route;
        } catch (java.io.IOException e) {
            throw new AuthException(AuthException.Reason.UNAVAILABLE, "Proxy did not start: " + e.getMessage(), e);
        }
    }

    /**
     * The account's ships from the site, for the account window, without the game: the website login the bot
     * does (saved dosid, else another server's, the password last — new dosids are kept), through the account's
     * proxy (none reachable = no login), then the hangar list. Kept in the account's settings.
     *
     * @throws java.io.IOException with a message to show in the window
     */
    public static List<orbit.config.AccountSettings.Ship> siteShips(Vault vault, String account) throws java.io.IOException {
        orbit.secrets.Account a = vault.get(loginOf(account));
        if (a == null) {
            throw new java.io.IOException("account is not in the vault");
        }
        orbit.secrets.ProxySpec spec;
        try {
            spec = a.proxySpec();
        } catch (IllegalArgumentException e) {
            throw new java.io.IOException("invalid proxy: " + e.getMessage());
        }
        try (ProxyRoute route = spec.direct() ? ProxyRoute.none() : ProxyRoute.of(spec)) {
            route.verify();
            AuthClient auth = new AuthClient(new HttpSession("", route.httpProxy()), AuthClient.Endpoints.production());
            GameSession session = new AccountLogin(auth, vault, loginOf(account), serverOf(account)).login();
            List<orbit.auth.Hangars.Hangar> list = new orbit.auth.Hangars(auth.http(), session.host()).list();
            List<orbit.config.AccountSettings.Ship> ships = list.stream()
                    .map(h -> new orbit.config.AccountSettings.Ship(h.id(), h.ship(), h.design())).toList();
            synchronized (OrbitMain.class) {
                var file = orbit.config.AccountSettings.DEFAULT_FILE;
                var all = orbit.config.AccountSettings.load(file);
                all.with(account, all.account(account).withHangars(ships)).save(file);
            }
            return ships;
        } catch (AuthException e) {
            throw new java.io.IOException(e.getMessage());
        }
    }

    /**
     * Several accounts in one program: each with its own web login, game connection, sessions, window
     * tab in the window and log ({@code logs/orbit-<account>.log}); the vault and what the bot learns
     * (Cubikon spawns) are shared. Logins are spread out so the site does not see a burst. A tab's stop
     * button stops that account; closing the window stops all; the program ends when all have stopped.
     */
    private static void many(Options o, Vault vault, ClientProfile profile) throws Exception {
        java.util.List<Sessions> all = new java.util.ArrayList<>();
        java.util.List<MainWindow.Tab> tabs = new java.util.ArrayList<>();
        java.util.Random random = new java.util.Random();
        long delay = 0;
        boolean gui = !o.headless && !java.awt.GraphicsEnvironment.isHeadless();
        for (String account : o.accounts) {
            if (vault.get(loginOf(account)) == null) {
                log.error("Account «{}» not in the vault — skipping", loginOf(account));
                continue;
            }
            if (!hasPlan(o, account)) {
                log.warn("Account «{}» has no config — skipping", account);
                continue;
            }
            Rig rig = rig(account, vault);
            org.slf4j.MDC.put("account", account);
            Sessions run = sessions(o, account, rig, profile, delay, () -> { });
            org.slf4j.MDC.remove("account");
            all.add(run);
            tabs.add(new MainWindow.Tab(rig.feed(), run.close(), run.config(), run.switchConfig()));
            log.info("Account «{}»: start in {} s", account, delay / 1_000);
            delay += 15_000 + random.nextInt(30_000);
        }
        if (all.isEmpty()) {
            System.err.println("No account started");
            System.exit(2);
        }
        if (gui) {
            // one window, a tab per account; closing it stops every account (each in its own thread)
            MainWindow.open(tabs, () -> all.forEach(r -> Thread.ofPlatform().name("stop").start(r.close())));
        }
        Runtime.getRuntime().addShutdownHook(new Thread(() -> all.forEach(r -> r.close().run())));
        for (Sessions r : all) {
            r.thread().join();
        }
        log.info("All accounts stopped");
        System.exit(0);
    }

    /**
     * The account's equipment on the website, through the login's web session (and so its proxy): the active ship's
     * hangar view and the inventory page's item move.
     */
    private static orbit.bot.run.HangarAccess hangarFor(AuthClient auth, GameConnection conn) {
        return new orbit.bot.run.HangarAccess() {
            private orbit.auth.Hangars site() {
                return new orbit.auth.Hangars(auth.http(), conn.session().host());
            }

            /** The active ship's hangar, asked once: the site refuses a call right after another (live 2026-11-14). */
            private volatile int hangar;

            private int active() throws java.io.IOException {
                if (hangar == 0) {
                    hangar = site().list().stream().filter(orbit.auth.Hangars.Hangar::active).findFirst()
                            .orElseThrow(() -> new java.io.IOException("cannot tell the active ship on the site")).id();
                    try {
                        Thread.sleep(3_000 + (long) (Math.random() * 3_000));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new java.io.IOException("interrupted");
                    }
                }
                return hangar;
            }

            @Override
            public java.util.List<Cpu> cpus(String loot) throws java.io.IOException {
                int h = active();
                return site().items(h, loot).stream().filter(i -> i.spare() || i.hangar() == h)
                        .map(i -> new Cpu(i.id(), i.spare(), i.charges(), i.configs())).toList();
            }

            @Override
            public void move(String id, int config, boolean toShip) throws java.io.IOException {
                site().move(active(), id, config, toShip, "extras");
            }

            @Override
            public java.util.Map<Integer, java.util.List<String>> petLasers() throws java.io.IOException {
                return site().petItems(active(), "lasers");
            }

            @Override
            public void petLasersOff(int config, java.util.List<String> ids) throws java.io.IOException {
                site().move(active(), ids, config, false, "pet", "lasers");
            }
        };
    }

    /** The shop tab of the cloaking CPUs. */
    static final String SPECIALS = "Specials";

    /** The website shop of the logged-in account, through the same web session the login used. */
    private static orbit.bot.run.ShopAccess shopFor(AuthClient auth, GameConnection conn) {
        return new orbit.bot.run.ShopAccess() {
            private final java.util.Map<String, orbit.auth.Shop.Item> items = new java.util.concurrent.ConcurrentHashMap<>();
            /** Items of the «Specials» tab: bought with that tab as the referer, as its page sends the purchase. */
            private final java.util.Set<String> special = java.util.concurrent.ConcurrentHashMap.newKeySet();

            private orbit.auth.Shop shop() {
                return new orbit.auth.Shop(auth.http(), conn.session().host());
            }

            @Override
            public java.util.Map<String, Offer> offers() throws java.io.IOException {
                var ammo = shop().ammunition();
                items.putAll(ammo);
                java.util.Map<String, Offer> out = new java.util.LinkedHashMap<>();
                ammo.forEach((id, i) -> out.put(id, new Offer(id, i.price(), i.uridium(), i.maxAmount())));
                // the cloaking CPUs are on the «Specials» tab (category "special", the price the account pays there now:
                // premium and sales change it); a CL04K-XS rule found no offer while only the ammunition page was read
                try {
                    shop().byLoot(SPECIALS).forEach((loot, i) -> {
                        if (loot.startsWith("equipment_extra_cpu_cl04k") && i.price() >= 0) {
                            items.put(loot, i);
                            special.add(loot);
                            out.put(loot, new Offer(loot, i.price(), i.uridium(), i.maxAmount()));
                        }
                    });
                } catch (java.io.IOException | RuntimeException e) {
                    log.debug("Shop: the Specials tab not read: {}", e.toString());
                }
                // without that tab, CL04K-XL as a reference setup buys it (one at a time, 15 750 uridium)
                orbit.auth.Shop.Item cloak = new orbit.auth.Shop.Item("equipment_extra_cpu_cl04k-xl", "special", "CL04K-XL",
                        15_750, "uridium", 1);
                items.putIfAbsent(cloak.id(), cloak);
                out.putIfAbsent(cloak.id(), new Offer(cloak.id(), cloak.price(), true, 1));
                return out;
            }

            @Override
            public java.util.Map<String, Offer> boosterOffers() throws java.io.IOException {
                var boosters = shop().boosters();
                items.putAll(boosters);
                java.util.Map<String, Offer> out = new java.util.LinkedHashMap<>();
                boosters.forEach((id, i) -> out.put(i.code(), new Offer(id, i.price(), i.uridium(), i.maxAmount())));
                return out;
            }

            @Override
            public Daily galaxyCoupon() throws java.io.IOException {
                orbit.auth.Shop.Item i = shop().byLoot(SPECIALS).get(orbit.bot.run.BuyWatch.GALAXY_COUPON);
                if (i == null) {
                    return null;
                }
                items.put(i.id(), i);
                special.add(i.id());
                return new Daily(new Offer(i.id(), i.price(), i.uridium(), i.maxAmount()), i.dailyMax(), i.dailyLeft());
            }

            @Override
            public String buy(String item, int amount) throws java.io.IOException {
                orbit.auth.Shop.Item i = items.get(item);
                if (i == null) {
                    throw new java.io.IOException("not in the shop");
                }
                String answer = special.contains(item) ? shop().purchase(i, amount, SPECIALS) : shop().purchase(i, amount);
                if (orbit.auth.Shop.isError(answer)) {
                    throw new java.io.IOException("the shop refused: " + answer);
                }
                return answer;
            }
        };
    }

    /** A config to run: {@code --config}, the account's config or its timetable. */
    private static boolean hasPlan(Options o, String account) throws java.io.IOException {
        if (o.config != null) {
            return true;
        }
        var acc = orbit.config.AccountSettings.load(orbit.config.AccountSettings.DEFAULT_FILE).account(account);
        boolean plan = acc.config() != null || (acc.schedule().enabled() && !acc.schedule().entries().isEmpty());
        if (!plan) {
            log.info("No config chosen (--config or «Accounts» in orbit configs) — the bot only keeps the connection");
        }
        return plan;
    }

    /** A checked config, or {@code null} (logged) when it cannot run; {@code exitOnError} for the start. */
    private static orbit.config.BotConfig loadConfig(String name, boolean exitOnError) throws java.io.IOException {
        orbit.config.BotConfig c;
        try {
            c = orbit.config.ConfigStore.openDefault().load(name);
        } catch (java.io.IOException e) {
            if (exitOnError) {
                throw e;
            }
            log.error("Config «{}»: {}", name, e.getMessage());
            return null;
        }
        List<orbit.config.ConfigCheck.Problem> problems = orbit.config.ConfigCheck.check(c, orbit.world.maps.MapCatalog.bundled());
        for (orbit.config.ConfigCheck.Problem p : problems) {
            log.warn("Config «{}»: {}", name, p);
        }
        if (orbit.config.ConfigCheck.hasErrors(problems)) {
            if (exitOnError) {
                System.err.println("Config «" + name + "» has errors — bot not started");
                System.exit(2);
            }
            log.error("Config «{}» has errors — session skipped", name);
            return null;
        }
        log.info("Config «{}»: module {}, map {}", name, c.module(),
                orbit.world.maps.MapCatalog.bundled().info(c.general().workingMap()).name());
        return c;
    }

    /**
     * Sessions: the planner says when to play which config (timetable, work/break, {@code --minutes});
     * each session is a fresh login, played until its end, then a logout at a portal; between them the
     * bot is offline. Closing the window or {@code local/stop-<account>} ends it all gracefully.
     */
    /** An account's sessions: the thread, and a graceful stop (logout at a portal) for the window or the end. */
    /**
     * @param config       the config the account runs now
     * @param switchConfig run another config from now on (also saved as the account's config)
     */
    /** @param kill ends everything at once: the connection is closed without flying to a portal */
    record Sessions(Thread thread, Runnable close, java.util.function.Supplier<String> config,
                            java.util.function.Consumer<String> switchConfig, Runnable kill) {
    }

    static Sessions sessions(Options o, String accountName, Rig rig, ClientProfile profile, long startDelayMs,
                                     Runnable endedByItself) throws java.io.IOException {
        return sessions(o, accountName, rig, profile, startDelayMs, endedByItself, null, null);
    }

    /**
     * @param crewLeader a LoW crew leader's account this one runs for as his helper (docs/LOW.md §11): no timetable, no
     *                   work/break, the config {@code crewConfig} with the helper's role; {@code null} = its own plan
     */
    static Sessions sessions(Options o, String accountName, Rig rig, ClientProfile profile, long startDelayMs,
                                     Runnable endedByItself, String crewLeader, String crewConfig) throws java.io.IOException {
        java.util.function.UnaryOperator<orbit.config.BotConfig> override = orbit.bot.mod.LowModule.override(accountName,
                crewLeader);
        WorldFeed feed = rig.feed();
        AuthClient auth = rig.auth();
        SessionSource source = rig.source();
        GameListener listener = rig.listener();
        var account = orbit.config.AccountSettings.load(orbit.config.AccountSettings.DEFAULT_FILE).account(accountName);
        var planner = new orbit.config.SessionPlanner(account, o.config, accountName.hashCode(), new java.util.Random());
        Path stopFile = Path.of("local", "stop-" + accountName);
        java.util.Map<String, String> logContext = org.slf4j.MDC.getCopyOfContextMap();
        java.util.concurrent.atomic.AtomicReference<String> playing = new java.util.concurrent.atomic.AtomicReference<>(
                crewLeader != null ? crewConfig : o.config != null ? o.config : account.config());
        // the leveling configs' formation and pet by what the account owns (LevelGear), after the LoW crew's override
        java.util.function.UnaryOperator<orbit.config.BotConfig> gear = LevelGear.override(feed::snapshot, playing::get);
        java.util.function.UnaryOperator<orbit.config.BotConfig> lowOverride = override;
        java.util.function.UnaryOperator<orbit.config.BotConfig> configOverride = lowOverride == null ? gear
                : c -> gear.apply(lowOverride.apply(c));
        long testEnd = o.minutes > 0 ? System.currentTimeMillis() + o.minutes * 60_000L : Long.MAX_VALUE;
        java.util.concurrent.atomic.AtomicBoolean closed = new java.util.concurrent.atomic.AtomicBoolean();
        java.util.concurrent.atomic.AtomicReference<ModuleRun> current = new java.util.concurrent.atomic.AtomicReference<>();
        // chosen in the window: wins over the plan until the program ends
        java.util.concurrent.atomic.AtomicReference<String> chosen = new java.util.concurrent.atomic.AtomicReference<>();
        // the header's live switch, for the leveling strategist (set below, once it is built)
        java.util.concurrent.atomic.AtomicReference<java.util.function.Consumer<String>> switcher =
                new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.atomic.AtomicReference<GameConnection> currentConn = new java.util.concurrent.atomic.AtomicReference<>();
        // «Play by hand»: the window hands this account's game to the official client and back
        HandPlay.register(accountName, currentConn::get, feed::runner, rig.route(), feed);
        // the account's site of the last game session (the hangars are switched there between sessions)
        java.util.concurrent.atomic.AtomicReference<String> lastHost = new java.util.concurrent.atomic.AtomicReference<>();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            GameConnection c = currentConn.get();
            if (c != null) {
                c.close();
            }
        }));
        // one summary line an hour on the clock, while the account runs
        Thread.ofPlatform().name("hourly-" + accountName).daemon().start(() -> {
            if (logContext != null) {
                org.slf4j.MDC.setContextMap(logContext);
            }
            HourlyReport hourly = HourlyReport.of(feed);
            DailyTotals daily = DailyTotals.of(accountName);
            StockBook stock = StockBook.of(accountName);
            while (!closed.get()) {
                try {
                    Thread.sleep(1_000);
                } catch (InterruptedException e) {
                    break;
                }
                long nowMs = System.currentTimeMillis();
                hourly.tick(nowMs, feed.sessionStartNanos() != 0 && !feed.loggedOut());
                MemoryReport.tick(nowMs); // the program's memory, one line an hour
                daily.update(HourlyReport.Totals.of(feed), nowMs); // the Today totals over all runs
                stock.update(feed.snapshot().inventory().resources(), nowMs); // the Plus parts in store
            }
            long endMs = System.currentTimeMillis();
            hourly.finish(endMs, false); // the hour begun so far, not lost with the stop
            daily.update(HourlyReport.Totals.of(feed), endMs);
            daily.flush();
        });
        Thread sessions = Thread.ofPlatform().name("sessions-" + accountName).start(() -> {
            if (logContext != null) {
                org.slf4j.MDC.setContextMap(logContext);
            }
            try {
                // a regular update waits while the account is amid a gate, LoW or an escort (docs/UPDATE.md); told before
                // the login queue, so an account still queued is logged out and started again with the others
                orbit.app.update.Updater.accountStarted(accountName,
                        () -> orbit.config.GateCatalog.instanced(feed.snapshot().hero().mapId()));
                if (startDelayMs > 0) {
                    restUntil(feed, closed, stopFile, java.time.LocalDateTime.now().plusNanos(startDelayMs * 1_000_000),
                            "Login queue");
                }
                boolean rested = false;
                int failures = 0; // sessions in a row whose game connection ended by itself
                boolean waitedForUpdate = false; // the wait for the bot update after a game patch is logged once
                int notDockedTries = 0; // logins again because the site saw the ship undocked (one ship change)
                orbit.bot.run.BotRunner afterShipChange = null; // the session a ship change continues
                while (!closed.get() && System.currentTimeMillis() < testEnd) {
                    java.time.LocalDateTime now = java.time.LocalDateTime.now();
                    var plan = crewLeader != null
                            ? new orbit.config.SessionPlanner.Plan(crewConfig, null, java.time.Duration.ZERO,
                                    "LoW helper for «" + crewLeader + "»")
                            : planner.next(now, name -> {
                                try {
                                    return orbit.config.ConfigStore.openDefault().load(name).session();
                                } catch (java.io.IOException e) {
                                    return null;
                                }
                            });
                    java.time.LocalDateTime limit = testEnd == Long.MAX_VALUE ? null
                            : java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(testEnd),
                                    java.time.ZoneId.systemDefault());
                    if (!plan.online()) {
                        afterShipChange = null; // a break between: the next login is a new session
                        restUntil(feed, closed, stopFile, earlier(plan.until(), limit), capitalized(plan.reason()));
                        rested = true;
                        continue;
                    }
                    if (rested) {
                        // after a break the accounts would all log in the same second: keep their queue
                        rested = false;
                        long queue = startDelayMs + java.util.concurrent.ThreadLocalRandom.current().nextLong(3_000, 20_000);
                        restUntil(feed, closed, stopFile, earlier(now.plusNanos(queue * 1_000_000), limit), "Login queue");
                        continue;
                    }
                    String cfgName = chosen.get() != null ? chosen.get() : plan.config();
                    playing.set(cfgName);
                    orbit.config.BotConfig cfg = loadConfig(cfgName, false);
                    if (cfg == null) {
                        afterShipChange = null;
                        restUntil(feed, closed, stopFile, now.plusMinutes(1), "Error in config «" + cfgName + "»");
                        continue;
                    }
                    long end = plan.until() == null ? Long.MAX_VALUE
                            : plan.until().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                    String why = plan.reason();
                    if (testEnd < end) {
                        end = testEnd;
                        why = "--minutes " + o.minutes;
                    }
                    orbit.bot.run.BotRunner previous = afterShipChange;
                    afterShipChange = null;
                    if (previous != null) {
                        feed.resumeSession(); // a ship change is no new session: clock, counters, memory go on
                    } else {
                        feed.newSession();
                    }
                    GameConnection conn = new GameConnection(source, listener, ConnectionSettings.defaults(rig.route().connector()),
                            StartupSequence.clientLike(profile));
                    currentConn.set(conn);
                    java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
                    Thread game = Thread.ofPlatform().name("game-" + accountName).start(() -> {
                        if (ctx != null) {
                            org.slf4j.MDC.setContextMap(ctx);
                        }
                        conn.run();
                    });
                    orbit.bot.run.AccountShips ships = accountShips(accountName);
                    if (previous != null) {
                        ships.setStartShip(0); // after a ship change: on the ship the change chose, not back to the start one
                    }
                    ModuleRun run = startModule(feed, conn, cfgName, cfg, end, why, profile, stopFile,
                            shopFor(auth, conn), () -> !game.isAlive(), ships, previous, configOverride);
                    current.set(run);
                    run.runner().setClickHold(clickHold(accountName));
                    run.runner().setHangar(hangarFor(auth, conn));
                    run.runner().setSkylab(skylabFor(auth, conn, feed));
                    run.runner().setRefresh(conn::refresh);
                    // every module: which ship is in use, and the list the Hangar window shows (it used to be read
                    // for palladium only, and the ship list stayed empty otherwise)
                    watchHangar(auth, conn, run.runner(), lastHost, accountName, cfg, ships);
                    watchSkylab(auth, conn, feed, game);
                    watchCalendar(auth, conn, feed, accountName, game);
                    LevelWatch.start(auth, conn, feed, accountName, playing::get, game::isAlive, run.runner()::status,
                            run.runner()::requestShip, conn::refresh, run.runner()::requestRefit,
                            name -> {
                                var s = switcher.get();
                                if (s != null) {
                                    s.accept(name);
                                }
                            }); // «Leveling» only
                    watchLab(conn, game);
                    feed.setRefreshInfo(() -> refreshInfo(auth, conn, feed));
                    feed.setRenamer(() -> conn.closed() || conn.session() == null || conn.session().host() == null ? null
                            : new orbit.auth.PilotName(auth.http(), conn.session().host()));
                    planRefresh(conn, run.runner(), game);
                    if (closed.get()) {
                        // stopped while logging in: the stop found no module to finish, so finish this one
                        Thread.ofPlatform().name("stop-" + accountName).start(() -> run.finish(conn,
                                () -> orbit.config.GateCatalog.instanced(feed.snapshot().hero().mapId())));
                    }
                    run.done().await();
                    conn.close();
                    game.join(10_000);
                    current.set(null);
                    if (conn.trouble() != null) {
                        // a kick, a login from elsewhere, a typed server line: no retries, a person checks first
                        log.error("Account stopped: {}. No more login retries — check the account", conn.trouble());
                        feed.alert(conn.trouble());
                        break;
                    }
                    int wantHangar = run.runner().hangarRequest();
                    // a stop asked for while it logged out for the ship change wins over the change (live
                    // 2026-12-04: the stop file came 4 s after «ship change», was taken, and the account logged in again)
                    if (wantHangar != 0 && !closed.get() && !run.commanded().get() && lastHost.get() != null) {
                        // the module asked for another ship (two-ship palladium): switch it on the site, log in again
                        boolean switched;
                        try {
                            switched = switchHangar(auth, source, lastHost.get(), wantHangar, cfg, feed,
                                    () -> closed.get() || java.nio.file.Files.exists(stopFile), SWITCH_GAP_MS,
                                    SWITCH_REFUSED_FIRST_MS);
                        } catch (NotDocked e) {
                            if (++notDockedTries <= NOT_DOCKED_TRIES) {
                                // the logout hung and the connection was closed: the ship is still in space, the site
                                // switches only a docked one — in again with this ship, the module asks for the change
                                // again and this time the logout goes through (another account the same minute: out in 5 s)
                                log.warn("Ship change: the site says the ship is not at a station («{}») — logging in again to"
                                        + " log out properly (try {} of {})", e.getMessage(), notDockedTries, NOT_DOCKED_TRIES);
                                continue;
                            }
                            log.warn("Cannot change ship: the site says the ship is not at a station «{}» even after logging"
                                    + " in again {} times", e.getMessage(), NOT_DOCKED_TRIES);
                            switched = false;
                        }
                        if (!switched) {
                            if (!closed.get() && !java.nio.file.Files.exists(stopFile)) {
                                log.error("Ship not changed on the site — account stopped so as not to log in and out"
                                        + " in a loop; check the palladium ships in the account settings");
                            }
                            break;
                        }
                        failures = 0;
                        notDockedTries = 0;
                        if (levelingConfig(playing.get())) {
                            // the leveling mode: the new ship fitted before the login, out of the game (docs/LEVELING.md)
                            LevelWatch.fitOffline(new orbit.auth.Hangars(auth.http(), lastHost.get()), accountName);
                        }
                        afterShipChange = run.runner();
                        continue;
                    }
                    if (run.connectionEnded().get() && !closed.get()
                            && orbit.protocol.ProtocolOutdatedException.MESSAGE.equals(feed.state())
                            && orbit.app.update.Updater.active() && orbit.app.update.Updater.auto()) {
                        // a game patch: the bot installs its update by itself and starts this account again
                        // (docs/UPDATE.md); till then offline, the game tried again now and then
                        orbit.app.update.Updater.protocolOutdated(orbit.protocol.ProtocolOutdatedException.lastServerVersion());
                        failures = 0;
                        if (!waitedForUpdate) {
                            log.warn("The game was updated — waiting for the bot update, it installs by itself");
                            waitedForUpdate = true;
                        }
                        restUntil(feed, closed, stopFile, earlier(java.time.LocalDateTime.now()
                                .plus(orbit.app.update.Updater.WAIT_FOR_UPDATE), limit), orbit.app.update.Updater.WAITING);
                        continue;
                    }
                    if (run.connectionEnded().get() && !closed.get()
                            && orbit.protocol.ProtocolOutdatedException.MESSAGE.equals(feed.state())) {
                        orbit.app.update.Updater.protocolOutdated(orbit.protocol.ProtocolOutdatedException.lastServerVersion());
                    }
                    if (run.connectionEnded().get() && !closed.get()) {
                        // the login failed or the server ended the session: try again later, a few times
                        String reason = feed.state();
                        if (++failures >= MAX_FAILED_SESSIONS) {
                            log.error("Game connection failed {} times in a row — account stopped: {}", failures, reason);
                            break;
                        }
                        log.warn("Game connection ended ({}) — retry in {} min (attempt {} of {})", reason,
                                RETRY_AFTER_FAILURE.toMinutes(), failures, MAX_FAILED_SESSIONS);
                        restUntil(feed, closed, stopFile, earlier(java.time.LocalDateTime.now().plus(RETRY_AFTER_FAILURE),
                                limit), "Retrying login");
                        continue;
                    }
                    failures = 0;
                    if (closed.get() || run.commanded().get() || System.currentTimeMillis() >= testEnd
                            || run.runner().state() == orbit.bot.run.BotRunner.State.FAILED) {
                        break;
                    }
                    if (run.runner().finished()) {
                        // the module's work is over (EBG: the runs done, no CPU left): out, not in again
                        log.info("Module work finished — account stopped");
                        break;
                    }
                    orbit.bot.run.BotModule.Rest rest = run.runner().restRequest();
                    if (rest != null) {
                        // the module's rest (LoW's helpers till the leader gathers the group again): out, in again when it
                        // is over, the same plan
                        restUntil(feed, closed, stopFile, earlier(java.time.LocalDateTime.now().plus(
                                java.time.Duration.ofMillis(Math.max(60_000, rest.maxMs()))), limit), rest.reason(), rest.wake());
                        rested = true;
                        continue;
                    }
                    int honorBreak = run.runner().honorBreak();
                    if (honorBreak > 0) {
                        // honor lost for a kill: out for a while, then the same plan again (a new session)
                        restUntil(feed, closed, stopFile, earlier(java.time.LocalDateTime.now().plusMinutes(honorBreak), limit),
                                "Break: negative honor");
                        rested = true;
                        continue;
                    }
                    if (!plan.breakAfter().isZero() && System.currentTimeMillis() >= end - 1_000) {
                        restUntil(feed, closed, stopFile, earlier(java.time.LocalDateTime.now().plus(plan.breakAfter()), limit),
                                "Break");
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException | java.io.IOException e) {
                log.error("Session schedule error", e);
            }
            orbit.app.update.Updater.accountEnded(accountName);
            log.info("Sessions ended");
            if (!closed.get()) {
                endedByItself.run(); // limit, command, failure
            }
        });
        Runnable close = () -> {
            if (closed.getAndSet(true)) {
                return;
            }
            ModuleRun run = current.get();
            GameConnection c = currentConn.get();
            if (run != null && c != null) {
                run.finish(c, () -> orbit.config.GateCatalog.instanced(feed.snapshot().hero().mapId()));
            }
        };
        java.util.function.Consumer<String> switchConfig = name -> {
            chosen.set(name);
            playing.set(name);
            try {
                var file = orbit.config.AccountSettings.DEFAULT_FILE;
                var all = orbit.config.AccountSettings.load(file);
                all.with(accountName, all.account(accountName).withConfig(name))
                        .save(file);
            } catch (java.io.IOException e) {
                log.warn("Cannot save the config choice: {}", e.getMessage());
            }
            ModuleRun run = current.get();
            if (run != null) {
                run.watch().switchTo(name);
            }
        };
        switcher.set(switchConfig);
        if (crewLeader == null) {
            // Trinity Trials once a server day when the account's setting says so (docs/GALAXY-GATES.md §14)
            TrinityDaily.start(accountName, feed, playing::get, chosen, switchConfig, closed);
        }
        Runnable kill = () -> {
            closed.set(true);
            ModuleRun run = current.get();
            if (run != null) {
                run.stopRequested().set(true); // a stop, not a lost connection: no retry
            }
            GameConnection c = currentConn.get();
            if (c != null) {
                if (feed.sessionStartNanos() != 0 && !feed.loggedOut()) {
                    log.warn("Emergency stop: connection closed without logout at the portal");
                } else {
                    log.info("Stopped (not in game yet)");
                }
                c.close();
            }
        };
        return new Sessions(sessions, close, playing::get, switchConfig, kill);
    }

    /**
     * Reads the account's hangars once the game session is known and tells the runner which one is in use; logs
     * them (id, ship) — the two-ship palladium needs it to know whether the collect or the sell ship is out.
     */
    private static void watchHangar(AuthClient auth, GameConnection conn, orbit.bot.run.BotRunner runner,
                                    java.util.concurrent.atomic.AtomicReference<String> lastHost, String accountName,
                                    orbit.config.BotConfig cfg, orbit.bot.run.AccountShips ships) {
        java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofVirtual().name("hangars").start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            try {
                // as long as the login takes: a minute was the limit, and after the maintenance of 2026-12-02 the login
                // came 9 min later — the hangars were never read, the two-ship palladium did not know its ship and flew
                // the full hold to 5-2 itself (live run)
                while (!conn.closed() && (conn.session() == null || conn.session().host() == null)) {
                    Thread.sleep(500);
                }
                if (conn.session() == null || conn.session().host() == null) {
                    return;
                }
                String host = conn.session().host();
                lastHost.set(host);
                var list = new orbit.auth.Hangars(auth.http(), host).list();
                rememberHangars(accountName, list, cfg);
                var pair = accountShips(accountName); // an imported profile's pair may have just been moved to the account
                ships.setPalladium(pair.palladiumCollect(), pair.palladiumSell());
                if (!HANGAR_SHAPE_LOGGED.getAndSet(true)) {
                    log.info("Hangars: site response fields (no values) — {}", orbit.auth.Hangars.lastShape());
                }
                var active = list.stream().filter(orbit.auth.Hangars.Hangar::active).findFirst().orElse(null);
                log.info("Hangars: ships {}; now {}", list.size(), active == null ? "unclear"
                        : new orbit.config.AccountSettings.Ship(active.id(), active.ship(), active.design()).label());
                if (active != null) {
                    runner.setActiveHangar(active.id());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (java.io.IOException | RuntimeException e) {
                log.warn("Hangars cannot be read from the site: {}", e.getMessage());
            }
        });
    }

    /** The bot's way to the account's Skylab: the page read and the transport sent through the game session's site. */
    private static orbit.bot.run.SkylabAccess skylabFor(AuthClient auth, GameConnection conn, WorldFeed feed) {
        return new orbit.bot.run.SkylabAccess() {
            private orbit.auth.Skylab site() throws java.io.IOException {
                var session = conn.session();
                if (session == null || session.host() == null) {
                    throw new java.io.IOException("no game session");
                }
                return new orbit.auth.Skylab(auth.http(), session.host()).keepAnswersIn(Path.of("local", "debug"));
            }

            @Override
            public Stock stock() throws java.io.IOException {
                orbit.auth.Skylab.Info info = site().read();
                feed.setSkylab(info);
                java.util.Map<String, Long> ores = new java.util.LinkedHashMap<>();
                info.ores().forEach(o -> ores.put(o.name(), o.amount()));
                return new Stock(info.transporting(), ores);
            }

            @Override
            public void transport(java.util.Map<String, Long> amounts, boolean fast) throws java.io.IOException {
                try {
                    feed.setSkylab(site().transport(amounts, fast));
                } catch (orbit.auth.Skylab.Refused r) {
                    throw new orbit.bot.run.SkylabAccess.Refused(r.getMessage(), r.page());
                }
            }
        };
    }

    /** Where the server day of each account's last claimed login calendar reward is kept. */
    static final Path CALENDAR_FILE = Path.of("local", "calendar.properties");
    /** The calendar is looked at this often while the game runs (a new server day, a failed claim). */
    static final long CALENDAR_EVERY_MS = 10 * 60_000L;
    static final long CALENDAR_RETRY_MS = 30 * 60_000L;

    /**
     * The daily login calendar (a common approach: right after the login): once the game session is known, and again after
     * every server midnight while the game thread lives, the site books the day — unless the account's settings turn it
     * off. The day claimed is remembered in {@link #CALENDAR_FILE}, so relogins and restarts do not ask again.
     */
    private static void watchCalendar(AuthClient auth, GameConnection conn, WorldFeed feed, String accountName,
                                      Thread game) {
        java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofVirtual().name("calendar").start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            java.util.Random random = new java.util.Random();
            // the game's Monthly Deluxe window: claimed in the game, a few seconds after its info came
            Thread.ofVirtual().name("deluxe").start(() -> {
                if (ctx != null) {
                    org.slf4j.MDC.setContextMap(ctx);
                }
                try {
                    Thread.sleep(8_000 + random.nextInt(7_000));
                    while (game.isAlive()) {
                        if (conn.session() != null) {
                            feed.deluxe().tick(System.currentTimeMillis(), claimsCalendar(accountName), conn::send);
                            if (!HandPlay.active(accountName)) {
                                feed.miniReward().tick(System.currentTimeMillis(), claimsCalendar(accountName), conn::send);
                            }
                        }
                        Thread.sleep(5_000 + random.nextInt(5_000));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (RuntimeException e) {
                    log.warn("Monthly Deluxe calendar: failed ({})", e.getMessage());
                }
            });
            try {
                Thread.sleep(30_000 + random.nextInt(60_000)); // after the login's own pages, not in their burst
                while (game.isAlive()) {
                    long next = CALENDAR_EVERY_MS;
                    String today = orbit.auth.DailyLogin.serverToday().toString();
                    var session = conn.session();
                    if (session != null && session.host() != null && claimsCalendar(accountName)
                            && !today.equals(calendarClaimed(accountName))) {
                        try {
                            var r = new orbit.auth.DailyLogin(auth.http(), session.host()).claim();
                            if (r.booked()) {
                                rememberCalendar(accountName, today);
                                log.info("Login calendar: reward for {} claimed", today);
                            } else if (r.already()) {
                                rememberCalendar(accountName, today);
                                log.info("Login calendar: reward for {} was already taken earlier", today);
                            } else {
                                log.warn("Login calendar: site replied {} ({}) — will retry in 30 min", r.status(),
                                        r.error().isEmpty() ? r.answer() : r.error());
                                next = CALENDAR_RETRY_MS;
                            }
                        } catch (java.io.IOException | RuntimeException e) {
                            log.warn("Login calendar: failed ({}) — will retry in 30 min", e.getMessage());
                            next = CALENDAR_RETRY_MS;
                        }
                    }
                    Thread.sleep(next + random.nextInt(60_000));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private static boolean claimsCalendar(String accountName) {
        try {
            return orbit.config.AccountSettings.load(orbit.config.AccountSettings.DEFAULT_FILE).account(accountName)
                    .claimsCalendar();
        } catch (java.io.IOException | RuntimeException e) {
            return true;
        }
    }

    private static final Object CALENDAR_LOCK = new Object();

    /** The server day last claimed for the account, {@code null} = never. */
    static String calendarClaimed(String accountName) {
        synchronized (CALENDAR_LOCK) {
            return readCalendar().getProperty(accountName);
        }
    }

    static void rememberCalendar(String accountName, String day) {
        synchronized (CALENDAR_LOCK) {
            java.util.Properties p = readCalendar();
            p.setProperty(accountName, day);
            try {
                java.nio.file.Files.createDirectories(CALENDAR_FILE.getParent());
                try (var w = java.nio.file.Files.newBufferedWriter(CALENDAR_FILE)) {
                    p.store(w, "server day of the last claimed login calendar reward, per account");
                }
            } catch (java.io.IOException e) {
                log.warn("Login calendar: day not booked ({})", e.getMessage());
            }
        }
    }

    private static java.util.Properties readCalendar() {
        java.util.Properties p = new java.util.Properties();
        if (java.nio.file.Files.exists(CALENDAR_FILE)) {
            try (var r = java.nio.file.Files.newBufferedReader(CALENDAR_FILE)) {
                p.load(r);
            } catch (java.io.IOException e) {
                // unreadable: claimed again, which is harmless
            }
        }
        return p;
    }

    /** The lab's enrichment is asked this often (the client asks it whenever the cargo window opens). */
    static final long LAB_EVERY_MS = 5 * 60_000L;

    /** Asks the lab's enrichment every 5 min while the game thread lives (the login's own request is the first). */
    private static void watchLab(GameConnection conn, Thread game) {
        Thread.ofVirtual().name("lab").start(() -> {
            java.util.Random random = new java.util.Random();
            try {
                while (game.isAlive()) {
                    Thread.sleep(LAB_EVERY_MS + random.nextInt(30_000));
                    if (conn.session() != null) {
                        conn.send(new orbit.protocol.gen.LabUpdateRequest());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                log.warn("Cannot request enrichment: {}", e.getMessage());
            }
        });
    }

    /** The window's Refresh button: the lab asked and the Skylab read now. */
    private static void refreshInfo(AuthClient auth, GameConnection conn, WorldFeed feed) {
        java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofVirtual().name("refresh-info").start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            try {
                if (conn.session() != null) {
                    conn.send(new orbit.protocol.gen.LabUpdateRequest());
                }
                var session = conn.session();
                if (session != null && session.host() != null) {
                    feed.setSkylab(new orbit.auth.Skylab(auth.http(), session.host()).read());
                    log.info("Refreshed by the button: enrichment requested, Skylab read");
                }
            } catch (java.io.IOException | RuntimeException e) {
                log.warn("Refresh failed: {}", e.getMessage());
            }
        });
    }

    /** The Skylab page is read this often (common automation reads it every 5 min to build, every 20 to send), and up to this much later. */
    static final long SKYLAB_EVERY_MS = 20 * 60_000L;
    static final long SKYLAB_SPREAD_MS = 5 * 60_000L;

    /**
     * The account's Skylab from the website for the window's card (so every account shows its Skylab results in the
     * bot): once the game session is known, then every 20–25 min
     * while the game thread lives. Read only.
     */
    private static void watchSkylab(AuthClient auth, GameConnection conn, WorldFeed feed, Thread game) {
        java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofVirtual().name("skylab").start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            java.util.Random random = new java.util.Random();
            boolean told = false;
            try {
                Thread.sleep(20_000 + random.nextInt(40_000)); // after the login's own page loads, not in their burst
                while (game.isAlive()) {
                    var session = conn.session();
                    if (session != null && session.host() != null) {
                        try {
                            orbit.auth.Skylab.Info info = new orbit.auth.Skylab(auth.http(), session.host()).read();
                            feed.setSkylab(info);
                            if (!told) {
                                told = true;
                                long top = info.modules().stream().filter(m -> m.level() >= 20).count();
                                log.info("Skylab: modules {}, at level 20 {}; transport {}", info.modules().size(), top,
                                        info.transporting() ? "on the way" : "free");
                            }
                        } catch (java.io.IOException | RuntimeException e) {
                            log.warn("Skylab cannot be read from the site: {}", e.getMessage());
                        }
                    }
                    Thread.sleep(SKYLAB_EVERY_MS + (long) (random.nextDouble() * SKYLAB_SPREAD_MS));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /** A planned new login this often (a common refresh time: 40 min), and up to this much later. */
    static final long REFRESH_EVERY_MS = 40 * 60_000L;
    static final long REFRESH_SPREAD_MS = 5 * 60_000L;

    /**
     * A planned refresh (a relogin every 40 minutes, a common approach, but only at a calm moment): about
     * every 40 min, as soon as the bot is calm (no fight, no box, the next behemoth more than 2.5 min
     * off), the game connection logs in again; while the game thread lives.
     */
    private static void planRefresh(GameConnection conn, orbit.bot.run.BotRunner runner, Thread game) {
        java.util.Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofVirtual().name("refresh").start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            java.util.Random random = new java.util.Random();
            try {
                while (game.isAlive()) {
                    long due = System.currentTimeMillis() + REFRESH_EVERY_MS + (long) (random.nextDouble() * REFRESH_SPREAD_MS);
                    while (game.isAlive() && System.currentTimeMillis() < due) {
                        Thread.sleep(5_000);
                    }
                    long waited = System.currentTimeMillis();
                    while (game.isAlive() && !runner.calm()) {
                        Thread.sleep(2_000);
                    }
                    if (!game.isAlive()) {
                        return;
                    }
                    log.info("Scheduled relog (every ~40 min), quiet moment{}",
                            System.currentTimeMillis() - waited > 10_000
                                    ? " — waited for it " + (System.currentTimeMillis() - waited) / 1000 + " s" : "");
                    conn.refresh();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /** The account's wait after a click on the map (its settings, 1 s when none). */
    private static int clickHold(String accountName) {
        try {
            return orbit.config.AccountSettings.load(orbit.config.AccountSettings.DEFAULT_FILE).account(accountName)
                    .clickHold();
        } catch (java.io.IOException e) {
            return orbit.config.AccountSettings.Entry.DEFAULT_CLICK_HOLD_MS;
        }
    }

    /**
     * The account's ships for the bot: the palladium pair chosen in the account's settings ({@code 0} = none, the
     * module then takes the config's, imported from an external profile).
     */
    /** When the accounts' settings file was last written ({@code 0} = none). */
    private static long accountsStamp() {
        try {
            return Files.getLastModifiedTime(orbit.config.AccountSettings.DEFAULT_FILE).toMillis();
        } catch (java.io.IOException e) {
            return 0;
        }
    }

    private static orbit.bot.run.AccountShips accountShips(String accountName) {
        orbit.bot.run.AccountShips ships = new orbit.bot.run.AccountShips();
        try {
            var entry = orbit.config.AccountSettings.load(orbit.config.AccountSettings.DEFAULT_FILE).account(accountName);
            var p = entry.palladium();
            if (p != null && p.usable()) {
                ships.setPalladium(p.collect(), p.sell());
            }
            ships.setServiceShip(entry.serviceShip());
            ships.setStartShip(entry.startShip());
        } catch (java.io.IOException e) {
            log.warn("Cannot read account settings: {}", e.getMessage());
        }
        return ships;
    }

    /**
     * Keeps the site's list of ships in the account's settings (the account window picks from it); an account
     * without a palladium pair takes the config's one (imported), if both of those ships are the account's.
     */
    private static synchronized void rememberHangars(String accountName, List<orbit.auth.Hangars.Hangar> list,
                                                     orbit.config.BotConfig cfg) {
        try {
            var file = orbit.config.AccountSettings.DEFAULT_FILE;
            var all = orbit.config.AccountSettings.load(file);
            var entry = all.account(accountName); // main@ru5 without its own entry: main's, kept as its own from now
            List<orbit.config.AccountSettings.Ship> ships = list.stream()
                    .map(h -> new orbit.config.AccountSettings.Ship(h.id(), h.ship(), h.design())).toList();
            var next = entry.withHangars(ships);
            if (entry.palladium() == null || !entry.palladium().usable()) {
                var s = cfg.modules().get(orbit.config.BotConfig.Module.PALLADIUM.key());
                int c = s == null ? 0 : s.path("collectHangar").asInt(0);
                int sell = s == null ? 0 : s.path("sellHangar").asInt(0);
                var pair = new orbit.config.AccountSettings.PalladiumShips(c, sell);
                java.util.Set<Integer> ids = new java.util.HashSet<>();
                ships.forEach(x -> ids.add(x.id()));
                if (pair.usable() && ids.contains(c) && ids.contains(sell)) {
                    next = next.withPalladium(pair);
                    log.info("Palladium hangars moved from the config to the account settings");
                }
            }
            if (!next.equals(all.accounts().get(accountName))) {
                all.with(accountName, next).save(file);
            }
        } catch (java.io.IOException | RuntimeException e) {
            log.warn("Ship list cannot be saved: {}", e.getMessage());
        }
    }

    private static final java.util.concurrent.atomic.AtomicBoolean HANGAR_SHAPE_LOGGED =
            new java.util.concurrent.atomic.AtomicBoolean();

    private static String shipName(String lootId) {
        return lootId == null || lootId.isBlank() ? "?" : lootId.replaceFirst("^ship_", "");
    }

    /** Attempts at a failed switch, and the pause between them (a common pause is 12 s between hangar actions). */
    static final int SWITCH_TRIES = 3;
    static final long SWITCH_GAP_MS = 15_000;
    /**
     * A switch the site refuses with its own text («can again in …») is asked again this long at most — a common
     * approach asks again till it passes (live 2026-11-22 on int1: three tries within a minute, the account stopped).
     */
    static final long SWITCH_REFUSED_MAX_MS = 15 * 60_000;
    /** The pause after a refusal whose text names no wait: doubled each time, from 30 s up to 5 min. */
    static final long SWITCH_REFUSED_FIRST_MS = 30_000;
    static final long SWITCH_REFUSED_CAP_MS = 5 * 60_000;

    /**
     * Makes {@code want} the active ship on the site, then waits the module's extra pause (a common 5 s); a ship
     * the account does not have is never asked for. A failure is tried again after a pause, a few times; the site's
     * own refusal ({@link orbit.auth.Hangars.Refused}, «can again in …») is asked again after the wait it names
     * (else a growing pause) for up to {@link #SWITCH_REFUSED_MAX_MS}, the stop of the account ending it. A stale site login (a page instead of the list, after a long session) is
     * renewed once by a new site login, the same one a game login does.
     *
     * @return false when the ship could not be made active (the account then stops: no log in/out loop)
     */
    static boolean switchHangar(AuthClient auth, SessionSource source, String host, int want, orbit.config.BotConfig cfg,
            WorldFeed feed) throws InterruptedException {
        return switchHangar(auth, source, host, want, cfg, feed, () -> false, SWITCH_GAP_MS, SWITCH_REFUSED_FIRST_MS);
    }

    static boolean switchHangar(AuthClient auth, SessionSource source, String host, int want, orbit.config.BotConfig cfg,
            WorldFeed feed, java.util.function.BooleanSupplier stopped, long gapMs, long refusedFirstMs)
            throws InterruptedException {
        var hangars = new orbit.auth.Hangars(auth.http(), host);
        feed.setState("Ship change");
        boolean renewed = false;
        long refusedSince = 0;
        long refusedPause = refusedFirstMs;
        long next = Math.min(3_000, gapMs);
        for (int attempt = 1; ; attempt++) {
            if (!pause(next, stopped)) {
                return false;
            }
            next = gapMs;
            try {
                var list = hangars.list();
                if (list.stream().noneMatch(h -> h.id() == want)) {
                    log.error("Hangar {} not on the account — keeping the ship", want);
                    return false;
                }
                int active = list.stream().filter(orbit.auth.Hangars.Hangar::active).mapToInt(orbit.auth.Hangars.Hangar::id)
                        .findFirst().orElse(0);
                if (active != want) {
                    if (!pause(gapMs, stopped)) { // the list and the switch are two actions for the site
                        return false;
                    }
                    hangars.activate(active, want);
                    log.info("Ship changed on the site: hangar {} → {}", active, want);
                }
                break;
            } catch (orbit.auth.Hangars.Expired e) {
                if (renewed) {
                    log.warn("Cannot change ship: site login expired even after a new login");
                    return false;
                }
                renewed = true;
                log.info("Site login expired — logging in to the site again to change the ship");
                try {
                    source.fresh();
                } catch (orbit.auth.AuthException a) {
                    log.warn("Cannot change ship: new site login failed — {}", a.getMessage());
                    return false;
                }
                attempt = 0; // the tries start again with the new login
            } catch (orbit.auth.Hangars.Refused e) {
                if (notDocked(e.siteMessage())) {
                    // «only at a station»: the ship was left in space (a logout that hung, the connection closed) — no
                    // wait helps; the caller logs in again and logs out properly (live 2026-12-05, two accounts)
                    throw new NotDocked(e.siteMessage());
                }
                // the site's own «not yet»: its wait (or a growing pause), again and again, a common approach
                long now = System.currentTimeMillis();
                refusedSince = refusedSince == 0 ? now : refusedSince;
                long named = e.waitSeconds();
                long wait = named >= 0 ? named * 1_000 + Math.min(3_000, gapMs) : refusedPause;
                if (named < 0) {
                    refusedPause = Math.min(refusedPause * 2, SWITCH_REFUSED_CAP_MS);
                }
                if (now - refusedSince + wait > SWITCH_REFUSED_MAX_MS) {
                    log.warn("Cannot change ship: site refuses {} min — «{}»", (now - refusedSince) / 60_000,
                            e.siteMessage());
                    return false;
                }
                log.warn("Site does not allow a ship change yet: «{}» — again in {} s", e.siteMessage(), wait / 1000);
                feed.setState("Ship change: the site asks to wait");
                next = wait;
                attempt = 0; // a refusal is no failed try
            } catch (java.io.IOException e) {
                if (attempt >= SWITCH_TRIES) {
                    log.warn("Cannot change ship: {}", e.getMessage());
                    return false;
                }
                log.warn("Cannot change ship: {} — again in {} s", e.getMessage(), gapMs / 1000);
            }
        }
        var s = cfg.modules().get(orbit.config.BotConfig.Module.PALLADIUM.key());
        long extra = s == null ? 5 : Math.max(0, s.path("aditionalWaitingTime").asInt(5));
        Thread.sleep(2_000 + extra * 1_000);
        return true;
    }

    /** Logins again for one ship change after the site said the ship is not at a station. */
    static final int NOT_DOCKED_TRIES = 2;

    /** The site refused the ship change because the ship is not docked (left in space by a dropped connection). */
    static final class NotDocked extends RuntimeException {
        NotDocked(String siteMessage) {
            super(siteMessage);
        }
    }

    /** The site's «hangars can be switched only at a station» in any of its languages. */
    static boolean notDocked(String siteMessage) {
        String m = siteMessage == null ? "" : siteMessage.toLowerCase(java.util.Locale.ROOT);
        return m.contains("станци") || m.contains("station");
    }

    /** Sleeps {@code ms} in steps of a second; false as soon as the account is being stopped. */
    private static boolean pause(long ms, java.util.function.BooleanSupplier stopped) throws InterruptedException {
        long end = System.currentTimeMillis() + ms;
        while (System.currentTimeMillis() < end) {
            if (stopped.getAsBoolean()) {
                return false;
            }
            Thread.sleep(Math.min(1_000, Math.max(1, end - System.currentTimeMillis())));
        }
        return !stopped.getAsBoolean();
    }

    /** After this many sessions in a row without a game connection the account stops. */
    static final int MAX_FAILED_SESSIONS = 3;
    static final java.time.Duration RETRY_AFTER_FAILURE = java.time.Duration.ofMinutes(5);

    private static java.time.LocalDateTime earlier(java.time.LocalDateTime a, java.time.LocalDateTime b) {
        return a == null ? b : b == null ? a : a.isBefore(b) ? a : b;
    }

    private static String capitalized(String s) {
        return s == null || s.isEmpty() ? "Not in game" : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Offline until a moment (or a stop): the window shows why and until when. */
    private static void restUntil(WorldFeed feed, java.util.concurrent.atomic.AtomicBoolean closed, Path stopFile,
                                  java.time.LocalDateTime until, String why) throws InterruptedException {
        restUntil(feed, closed, stopFile, until, why, null);
    }

    /** The same, over as soon as {@code wake} says so (checked every second), when given. */
    /** Why a rest is: the status dot's colour while it lasts (docs/UI.md «Status colours»). */
    private static WorldFeed.Away awayOf(String why) {
        if (why.equals("Login queue")) {
            return WorldFeed.Away.STARTING;
        }
        if (why.equals("Retrying login")) {
            return WorldFeed.Away.RETRY;
        }
        if (why.startsWith("Error in config")) {
            return WorldFeed.Away.PROBLEM;
        }
        return WorldFeed.Away.PLANNED; // the schedule's breaks and rests, a module's rest, the wait for the bot update
    }

    private static void restUntil(WorldFeed feed, java.util.concurrent.atomic.AtomicBoolean closed, Path stopFile,
                                  java.time.LocalDateTime until, String why, java.util.function.BooleanSupplier wake)
            throws InterruptedException {
        feed.setAway(awayOf(why));
        try {
            restFor(feed, closed, stopFile, until, why, wake);
        } finally {
            feed.setAway(null);
        }
    }

    private static void restFor(WorldFeed feed, java.util.concurrent.atomic.AtomicBoolean closed, Path stopFile,
                                java.time.LocalDateTime until, String why, java.util.function.BooleanSupplier wake)
            throws InterruptedException {
        java.time.LocalDateTime end = until == null ? java.time.LocalDateTime.now().plusMinutes(1) : until;
        String text = why + (wake != null ? ", no longer than" : "") + " until " + end.toLocalTime().withNano(0);
        log.info("Offline: {}", text);
        feed.setState(text);
        feed.setAction(null);
        while (!closed.get() && java.time.LocalDateTime.now().isBefore(end) && (wake == null || !wake.getAsBoolean())) {
            if (Files.exists(stopFile)) {
                try {
                    Files.deleteIfExists(stopFile);
                } catch (java.io.IOException ignored) {
                    // checked again next second
                }
                closed.set(true);
                break;
            }
            Thread.sleep(1_000);
        }
    }

    /** A running module: the loop thread and a way to finish it with a logout. */
    /** @param connectionEnded the game connection ended by itself (failed login, server closed it), not a logout */
    private record ModuleRun(orbit.bot.run.BotRunner runner, java.util.concurrent.atomic.AtomicBoolean stopRequested,
                             CountDownLatch done, java.util.concurrent.atomic.AtomicBoolean commanded,
                             orbit.bot.run.ConfigWatch watch, java.util.concurrent.atomic.AtomicBoolean connectionEnded) {

        /**
         * Asks for a graceful stop (portal, logout) and waits for it; then closes. Amid a run (a gate, Trinity, LoW, an
         * escort: {@code inRun}) the game lets nobody out and the runner plays the stage on to the home portal, so the wait
         * has no limit there; the two minutes count only on an ordinary map. «Close now» ends it at once by its own way.
         * Live 2026-12-11: «Stop all» closed two accounts' connections amid a Trinity fight after two minutes.
         */
        void finish(GameConnection conn, java.util.function.BooleanSupplier inRun) {
            stopRequested.set(true);
            long free = System.nanoTime(); // the last moment seen amid a run (or the stop asked)
            boolean told = false;
            try {
                while (!done.await(1, java.util.concurrent.TimeUnit.SECONDS)) {
                    if (conn.closed()) {
                        break;
                    }
                    boolean running;
                    try {
                        running = inRun.getAsBoolean();
                    } catch (RuntimeException e) {
                        running = false;
                    }
                    if (running) {
                        if (!told) {
                            told = true;
                            log.info("Logout waits for the run's end (a gate or another instanced map)");
                        }
                        free = System.nanoTime();
                    } else if (System.nanoTime() - free > java.util.concurrent.TimeUnit.MINUTES.toNanos(2)) {
                        log.warn("Logout did not finish in two minutes — closing the connection");
                        break;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            conn.close();
        }
    }

    /**
     * Where modules keep what they learn: {@code local} for int1 (as before), {@code local/<server>} for
     * other servers — the same map id is another map with other cubes there.
     */
    private static Path dataDir(WorldFeed feed) {
        String server = feed.server();
        return server == null || server.isBlank() || server.equals("int1") ? Path.of("local") : Path.of("local", server);
    }

    private static ModuleRun startModule(WorldFeed feed, GameConnection conn, String configName,
                                         orbit.config.BotConfig config, long untilMillis, String untilReason,
                                         ClientProfile profile, Path stopFile, orbit.bot.run.ShopAccess shop,
                                         java.util.function.BooleanSupplier connectionOver, orbit.bot.run.AccountShips ships,
                                         orbit.bot.run.BotRunner previous,
                                         java.util.function.UnaryOperator<orbit.config.BotConfig> override) {
        orbit.world.maps.MapCatalog catalog = orbit.world.maps.MapCatalog.bundled();
        java.util.Random random = new java.util.Random();
        orbit.bot.nav.Navigator nav = new orbit.bot.nav.Navigator(feed::snapshot, conn::send, catalog, random, System::nanoTime);
        nav.setMapZones(feed::zonesReady, m -> MapFeatures.shared().zones(m));
        orbit.bot.nav.Traveler traveler = new orbit.bot.nav.Traveler(feed::snapshot, conn::send, nav, catalog, random,
                System::nanoTime);
        orbit.bot.act.Actions actions = new orbit.bot.act.Actions(feed::snapshot, conn::send, () -> {
            var session = conn.session();
            // between a ship change's logout and the new login there is no session yet: nothing is sent then
            return session == null ? null : new orbit.bot.act.Actions.Login(session.userId(), session.sessionId());
        }, orbit.bot.act.Actions.Screen.fromReadyString(profile.readyTypeStr()), random);
        orbit.bot.run.ShipSetup ship = new orbit.bot.run.ShipSetup(feed::snapshot, actions, System::nanoTime, random);
        // after a ship change the session's counters go on (live 2026-11-12: the session count restarted at 1)
        orbit.bot.run.Stats stats = previous != null && feed.stats() != null ? feed.stats() : new orbit.bot.run.Stats();
        feed.setStats(stats);
        orbit.bot.run.ConfigWatch watch = new orbit.bot.run.ConfigWatch(orbit.config.ConfigStore.openDefault(), configName,
                config, catalog, override);
        // the closed-map verdict only on a leveling config (a start account); other configs travel as at the stable point
        java.util.concurrent.atomic.AtomicReference<String> leveled = new java.util.concurrent.atomic.AtomicReference<>("");
        java.util.concurrent.atomic.AtomicBoolean leveling = new java.util.concurrent.atomic.AtomicBoolean();
        traveler.setClosedMaps(() -> {
            String n = watch.name();
            if (!java.util.Objects.equals(n, leveled.get())) {
                leveled.set(n);
                leveling.set(levelingConfig(n));
            }
            return leveling.get();
        });
        nav.setAvoidMines(() -> watch.current().general().avoidMines());
        nav.setAvoidBases(() -> watch.current().general().baseRadius());
        nav.setAvoidedZones(map -> {
            orbit.config.BotConfig.Zones z = watch.current().zones().get(map);
            return z == null ? null : z.avoided();
        });
        nav.setPreferredZones(map -> {
            orbit.config.BotConfig.Zones z = watch.current().zones().get(map);
            return z == null ? null : z.preferred();
        });
        orbit.bot.run.BotContext ctx = new orbit.bot.run.BotContext(feed::snapshot, watch::current, actions, nav, traveler,
                catalog, random, System::nanoTime, conn::repair, ship, dataDir(feed), stats, ships);
        orbit.bot.run.BotRunner runner = new orbit.bot.run.BotRunner(ctx, feed::loggedOut, feed::setAction);
        if (previous != null) {
            runner.carryOver(previous);
        }
        runner.setShop(shop);
        runner.setLinkLost(feed::linkLost);
        feed.setRunner(runner);
        java.util.concurrent.atomic.AtomicBoolean stopRequested = new java.util.concurrent.atomic.AtomicBoolean();
        java.util.concurrent.atomic.AtomicBoolean commanded = new java.util.concurrent.atomic.AtomicBoolean();
        java.util.concurrent.atomic.AtomicBoolean connectionEnded = new java.util.concurrent.atomic.AtomicBoolean();
        orbit.bot.run.BehemothBreaks breaks = orbit.bot.run.BehemothBreaks.of(watch, runner);
        CountDownLatch done = new CountDownLatch(1);
        long until = untilMillis;
        java.util.Map<String, String> logContext = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofPlatform().name("bot-loop").daemon().start(() -> {
            if (logContext != null) {
                org.slf4j.MDC.setContextMap(logContext);
            }
            try {
                // not in game yet (logging in, or the server keeps refusing): a stop still ends it. The ship
                // must be this session's: the feed outlives a restart and still knows the last one's ship
                // logged in dead: the kill screen is this session's too, the runner takes the repair
                while (feed.sessionStartNanos() == 0 || feed.snapshot().death() == null
                        && (feed.snapshot().hero().id() == 0 || !feed.snapshot().hero().alive())) {
                    if (connectionOver.getAsBoolean()) {
                        connectionEnded.set(!stopRequested.get());
                        if (!stopRequested.get()) {
                            log.warn("Game login failed: {}", feed.state());
                        }
                        return;
                    }
                    if (stopRequested.get() || Files.exists(stopFile)) {
                        if (Files.exists(stopFile)) {
                            commanded.set(true);
                            try {
                                Files.deleteIfExists(stopFile);
                            } catch (java.io.IOException e) {
                                log.warn("Cannot delete {}: {}", stopFile, e.getMessage());
                            }
                        }
                        log.info("Stopped before entering the game");
                        return;
                    }
                    Thread.sleep(500);
                }
                Thread.sleep(4_000 + random.nextInt(3_000)); // look around after logging in
                if (until != Long.MAX_VALUE) {
                    log.info("Bot runs until {} ({}), then will leave the game",
                            java.time.LocalTime.ofInstant(java.time.Instant.ofEpochMilli(until),
                                    java.time.ZoneId.systemDefault()).withNano(0), untilReason);
                }
                long nextWatch = 0;
                long accountsStamp = accountsStamp();
                String account = stopFile.getFileName().toString().substring("stop-".length());
                while (true) {
                    if (System.currentTimeMillis() > nextWatch) {
                        if (watch.poll()) {
                            runner.configChanged();
                        }
                        // another config while the behemoth is waited for, when its config names one (docs/BLACKLIGHT.md)
                        breaks.tick();
                        // the account's ships changed in the account window while it runs (live 2026-11-16: the
                        // Skylab's ship set on a running account, the bot never switched): taken at once
                        long stamp = accountsStamp();
                        if (stamp != accountsStamp) {
                            accountsStamp = stamp;
                            var fresh = accountShips(account);
                            if (fresh.serviceShip() != ships.serviceShip()) {
                                log.info("Skylab ship: hangar {}", fresh.serviceShip() == 0 ? "not selected"
                                        : String.valueOf(fresh.serviceShip()));
                                ships.setServiceShip(fresh.serviceShip());
                            }
                            if (fresh.palladiumCollect() > 0 && fresh.palladiumSell() > 0) {
                                ships.setPalladium(fresh.palladiumCollect(), fresh.palladiumSell());
                            }
                        }
                        nextWatch = System.currentTimeMillis() + 1_000;
                    }
                    if (Files.exists(stopFile)) {
                        // another process asks for a graceful stop (portal, logout)
                        try {
                            Files.deleteIfExists(stopFile);
                        } catch (java.io.IOException e) {
                            log.warn("Cannot delete {}: {}", stopFile, e.getMessage());
                        }
                        commanded.set(true);
                        runner.stopWhenFree("on command");
                    }
                    if (stopRequested.get()) {
                        // the stop button: everything dropped, straight to the portal (live 2026-11-16: the cube camp
                        // "finished the fight" for three more cubes, its Protegits never stop shooting); in a gate
                        // the stop still plays the stage on till the home portal
                        runner.stop("by the button");
                    } else if (System.currentTimeMillis() > until) {
                        runner.stopWhenFree("time is up");
                    }
                    // not in a galaxy gate: there the stop plays the stage on, and a ship left amid NPCs needs the reconnect
                    if (runner.state() == orbit.bot.run.BotRunner.State.STOPPING && feed.linkLost()
                            && !orbit.config.GateCatalog.instanced(feed.snapshot().hero().mapId())) {
                        // the link lost while logging out: nothing to log out from — not a reconnect for an hour (live
                        // 2026-11-15: stopped at 16:01, the network gone at 16:11, retries till 17:01)
                        log.info("Connection dropped during logout — closing session without reconnect");
                        conn.close();
                        break;
                    }
                    if (connectionOver.getAsBoolean() && !feed.loggedOut()) {
                        if (!stopRequested.get()) {
                            connectionEnded.set(true);
                            log.warn("Game connection ended without logout: {}", feed.state());
                        }
                        break; // no connection: nothing to fly or log out with
                    }
                    runner.tick();
                    var st = runner.state();
                    if (st == orbit.bot.run.BotRunner.State.STOPPED || st == orbit.bot.run.BotRunner.State.FAILED) {
                        break;
                    }
                    Thread.sleep(100);
                }
                log.info("Bot finished: {}", runner.status());
                // a ship change goes on with the same session: no session summary then (live 2026-11-16: the zeros
                // logged at the Skylab's ship change read as the session's results gone)
                log.info(runner.hangarRequest() != 0 ? "Ship change — session continues for now: {}" : "Session result: {}",
                        feed.summary());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                log.error("Error in the bot loop", e);
            } finally {
                feed.setRunner(null);
                if (runner.state() == orbit.bot.run.BotRunner.State.STOPPED && !connectionEnded.get()) {
                    feed.endedByItself(); // the bot's own end (its module done, its limits): ordinary, not a problem
                }
                if (!stopRequested.get()) {
                    conn.close(); // finished by itself (time, deaths, error, command): the session is over
                }
                done.countDown();
            }
        });
        return new ModuleRun(runner, stopRequested, done, commanded, watch, connectionEnded);
    }

    /**
     * Development check of the navigator: once in game, waits a few seconds like a player looking
     * around, flies to the point (game coordinates, e.g. {@code 105/65}) and logs the flight.
     */
    private static void startFlightTest(WorldFeed feed, GameConnection conn, String target) {
        String[] xy = target.split("[/,]");
        double x = Double.parseDouble(xy[0].trim()) * 100;
        double y = Double.parseDouble(xy[1].trim()) * 100;
        java.util.Random random = new java.util.Random();
        orbit.bot.nav.Navigator nav = new orbit.bot.nav.Navigator(feed::snapshot, conn::send,
                orbit.world.maps.MapCatalog.bundled(), random, System::nanoTime);
        nav.setMapZones(feed::zonesReady, m -> MapFeatures.shared().zones(m));
        Thread.ofPlatform().name("bot-loop").daemon().start(() -> {
            try {
                while (feed.snapshot().hero().id() == 0) {
                    Thread.sleep(500);
                }
                Thread.sleep(4_000 + random.nextInt(3_000));
                log.info("Flight test: flying to {}/{}", (int) x / 100, (int) y / 100);
                feed.setAction("flying to " + (int) x / 100 + "/" + (int) y / 100);
                nav.moveTo(x, y, false);
                long nextLog = 0;
                while (!nav.idle()) {
                    nav.tick();
                    if (System.currentTimeMillis() > nextLog) {
                        var h = feed.snapshot().hero();
                        log.info("Flight: {}/{}, left {}, clicks {}", h.x() / 100, h.y() / 100,
                                (int) nav.remaining(), nav.clicks());
                        nextLog = System.currentTimeMillis() + 5_000;
                    }
                    Thread.sleep(100);
                }
                var h = feed.snapshot().hero();
                log.info("Flight test: arrived at {}/{} ({} clicks)", h.x() / 100, h.y() / 100, nav.clicks());
                feed.setAction(null);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    /** One leg of a test route: a map and optionally a point on it (game coordinates ×100). */
    private record Leg(orbit.world.maps.MapCatalog.MapInfo map, double x, double y) {

        static List<Leg> parse(String spec) {
            orbit.world.maps.MapCatalog catalog = orbit.world.maps.MapCatalog.bundled();
            List<Leg> legs = new java.util.ArrayList<>();
            if (spec == null) {
                return legs;
            }
            for (String target : spec.split(";")) {
                if (target.isBlank()) {
                    continue;
                }
                String[] parts = target.trim().split(":");
                orbit.world.maps.MapCatalog.MapInfo map = catalog.byName(parts[0].trim());
                if (map == null) {
                    throw new IllegalArgumentException("unknown map: " + parts[0]);
                }
                double x = Double.NaN;
                double y = Double.NaN;
                if (parts.length > 1) {
                    String[] xy = parts[1].split("[/,]");
                    x = Double.parseDouble(xy[0].trim()) * 100;
                    y = Double.parseDouble(xy[1].trim()) * 100;
                }
                legs.add(new Leg(map, x, y));
            }
            return legs;
        }
    }

    /**
     * Development scenario: {@code --go} legs, then {@code --hunt} on the last map, then {@code --then}
     * legs, then {@code --logout}. Survives a death: after the repair it flies back and carries on.
     */
    private static void startTravelTest(WorldFeed feed, GameConnection conn, String go, String hunt, String then,
                                        boolean logout, ClientProfile profile) {
        List<Leg> before = Leg.parse(go);
        List<Leg> after = Leg.parse(then);
        orbit.world.maps.MapCatalog catalog = orbit.world.maps.MapCatalog.bundled();
        java.util.Random random = new java.util.Random();
        orbit.bot.nav.Navigator nav = new orbit.bot.nav.Navigator(feed::snapshot, conn::send, catalog, random, System::nanoTime);
        nav.setMapZones(feed::zonesReady, m -> MapFeatures.shared().zones(m));
        orbit.bot.nav.Traveler traveler = new orbit.bot.nav.Traveler(feed::snapshot, conn::send, nav, catalog, random,
                System::nanoTime);
        orbit.bot.act.Actions actions = new orbit.bot.act.Actions(feed::snapshot, conn::send, () -> {
            var session = conn.session();
            // between a ship change's logout and the new login there is no session yet: nothing is sent then
            return session == null ? null : new orbit.bot.act.Actions.Login(session.userId(), session.sessionId());
        }, orbit.bot.act.Actions.Screen.fromReadyString(profile.readyTypeStr()), random);
        Thread.ofPlatform().name("bot-loop").daemon().start(() -> {
            try {
                waitAlive(feed);
                Thread.sleep(4_000 + random.nextInt(3_000));
                if (!travel(feed, traveler, before, catalog, actions)) {
                    return;
                }
                if (hunt != null) {
                    int huntMap = before.isEmpty() ? feed.snapshot().hero().mapId() : before.getLast().map().id();
                    String[] h = hunt.split(":", 2);
                    int count = Integer.parseInt(h[0].trim());
                    String name = h.length > 1 ? h[1].trim().toLowerCase() : "";
                    orbit.bot.act.Hunter hunter = new orbit.bot.act.Hunter(feed::snapshot, actions, nav, random,
                            System::nanoTime, ship -> ship.name().toLowerCase().contains(name), count);
                    log.info("Hunt: {} NPC{}", count, name.isEmpty() ? "" : " «" + name + "»");
                    feed.setAction("hunting");
                    long nextLog = 0;
                    long until = System.currentTimeMillis() + 15 * 60_000;
                    while (hunter.state() == orbit.bot.act.Hunter.State.HUNTING && System.currentTimeMillis() < until) {
                        var hero = feed.snapshot().hero();
                        if (!hero.alive()) {
                            Thread.sleep(500);
                            continue;
                        }
                        if (hero.mapId() != huntMap) {
                            // destroyed and repaired elsewhere: back to the hunting ground
                            log.info("Not on the hunting map — flying back to {}", catalog.info(huntMap).name());
                            if (!travel(feed, traveler, List.of(new Leg(catalog.info(huntMap), Double.NaN, Double.NaN)), catalog, actions)) {
                                return;
                            }
                            continue;
                        }
                        hunter.tick();
                        if (System.currentTimeMillis() > nextLog) {
                            log.info("Hunt: killed {}, boxes {}, HP {}%", hunter.kills(), hunter.boxes(),
                                    (int) (hero.health().hpPercent() * 100));
                            nextLog = System.currentTimeMillis() + 10_000;
                        }
                        Thread.sleep(100);
                    }
                    log.info("Hunt: {} — killed {}, boxes {}", hunter.state(), hunter.kills(), hunter.boxes());
                    nav.stop();
                }
                if (!travel(feed, traveler, after, catalog, actions)) {
                    return;
                }
                if (logout) {
                    Thread.sleep(1_000 + random.nextInt(2_000));
                    log.info("Logging out");
                    feed.setAction("exit");
                    actions.logout();
                    long until = System.currentTimeMillis() + 60_000;
                    while (!feed.loggedOut() && System.currentTimeMillis() < until) {
                        Thread.sleep(200);
                    }
                    log.info(feed.loggedOut() ? "Logged out" : "Server did not end the session within a minute");
                    conn.close();
                    System.exit(0);
                }
                log.info("Scenario finished");
                feed.setAction(null);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private static void waitAlive(WorldFeed feed) throws InterruptedException {
        while (feed.snapshot().hero().id() == 0 || !feed.snapshot().hero().alive()) {
            Thread.sleep(500);
        }
    }

    /** Below this hull share the ship is repaired before flying on (a jump may land among enemies). */
    static final double TRAVEL_MIN_HP = 0.7;

    /**
     * Repairs with the repair robot up to 90 % before a trip, when hurt and nobody attacks; gives up
     * after three minutes or when the robot is not available.
     */
    private static void healUp(WorldFeed feed, orbit.bot.act.Actions actions) throws InterruptedException {
        var h = feed.snapshot().hero();
        if (h.health().hpPercent() < 0 || h.health().hpPercent() >= TRAVEL_MIN_HP) {
            return;
        }
        var bot = feed.snapshot().items().get("equipment_extra_repbot_rep");
        if (bot == null || !bot.available()) {
            log.warn("Durability {}%, no repair robot — flying as is", (int) (h.health().hpPercent() * 100));
            return;
        }
        log.info("Durability {}% — repairing before the flight", (int) (h.health().hpPercent() * 100));
        feed.setAction("repair");
        long until = System.currentTimeMillis() + 3 * 60_000;
        long pressed = 0;
        while (System.currentTimeMillis() < until) {
            var w = feed.snapshot();
            if (w.hero().health().hpPercent() >= 0.9 || !w.hero().alive()) {
                break;
            }
            var item = w.items().get("equipment_extra_repbot_rep");
            if (w.hero().attackers().isEmpty() && item != null && item.remainingMs(feed.now()) == 0
                    && System.currentTimeMillis() - pressed > 10_000) {
                actions.useItem("equipment_extra_repbot_rep");
                pressed = System.currentTimeMillis();
            }
            Thread.sleep(500);
        }
        log.info("Durability {}%", (int) (feed.snapshot().hero().health().hpPercent() * 100));
    }

    /** Runs legs one after another; waits through a death and repair. False if a leg cannot be done. */
    private static boolean travel(WorldFeed feed, orbit.bot.nav.Traveler traveler, List<Leg> legs,
                                  orbit.world.maps.MapCatalog catalog, orbit.bot.act.Actions actions)
            throws InterruptedException {
        for (Leg leg : legs) {
            healUp(feed, actions);
            log.info("Travel to {}{}", leg.map().name(),
                    Double.isNaN(leg.x()) ? "" : " " + (int) leg.x() / 100 + "/" + (int) leg.y() / 100);
            feed.setAction("travel to " + leg.map().name());
            traveler.travel(leg.map().id(), leg.x(), leg.y());
            long nextLog = 0;
            while (traveler.state() == orbit.bot.nav.Traveler.State.TRAVELLING) {
                if (!feed.snapshot().hero().alive()) {
                    waitAlive(feed);
                    healUp(feed, actions);
                    traveler.travel(leg.map().id(), leg.x(), leg.y()); // repaired somewhere: plan again
                }
                traveler.tick();
                if (System.currentTimeMillis() > nextLog) {
                    var h = feed.snapshot().hero();
                    log.info("Travel: {} {}/{}, jumps {}", catalog.info(h.mapId()).name(), h.x() / 100, h.y() / 100,
                            traveler.jumps());
                    nextLog = System.currentTimeMillis() + 10_000;
                }
                Thread.sleep(100);
            }
            if (traveler.state() != orbit.bot.nav.Traveler.State.ARRIVED) {
                log.warn("Travel failed: {}", traveler.failure());
                return false;
            }
            var h = feed.snapshot().hero();
            log.info("Arrived: {} {}/{}", catalog.info(h.mapId()).name(), h.x() / 100, h.y() / 100);
        }
        return true;
    }

    /**
     * Development: on the kill screen, takes a repair that costs nothing (after a few seconds, like a
     * player reading the screen). Paid options are never chosen.
     */
    private static void startFreeRepair(WorldFeed feed, GameConnection conn, int faction, String prefer) {
        java.util.Random random = new java.util.Random();
        Thread.ofPlatform().name("repair").daemon().start(() -> {
            try {
                while (true) {
                    var w = feed.snapshot();
                    var d = w.death();
                    if (d != null) {
                        var free = d.freeRepair();
                        if ("portal".equals(prefer)) {
                            // repair at the jump gate if offered and free; a paid one is never taken
                            var gate = d.options().stream()
                                    .filter(op -> op.type() == orbit.protocol.gen.KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR)
                                    .findFirst().orElse(null);
                            if (gate != null && gate.affordable() && gate.price() == 0 && gate.cooldownSeconds() == 0) {
                                free = gate;
                            } else if (gate != null) {
                                log.warn("Repair at portal: price {}, waiting {} s — not taking, choosing a free one", gate.price(),
                                        gate.cooldownSeconds());
                            } else {
                                log.info("No repair at portal — taking the free one");
                            }
                        }
                        int f = w.hero().factionId() != 0 ? w.hero().factionId() : faction;
                        if (free == null) {
                            log.warn("No free repair — waiting for the player's choice");
                        } else if (f == 0) {
                            log.warn("Faction unknown — specify --faction 1|2|3");
                        } else {
                            Thread.sleep(3_000 + random.nextInt(5_000));
                            log.info("Repair: {}", free.button());
                            conn.repair(free.type(), f);
                            Thread.sleep(15_000);
                            continue;
                        }
                        Thread.sleep(30_000);
                    }
                    Thread.sleep(500);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    // ---- observer ----

    private static void observe(Options o) throws Exception {
        WorldFeed feed = new WorldFeed("watching the client");
        PacketTap.register((upstream, p, nanos) -> {
            if (upstream) {
                feed.onSent(p, nanos);
            } else {
                feed.onPacket(p, nanos);
            }
        });
        Thread socks = SnifferMain.start(o.port, o.direct, o.out);
        feed.setState("Waiting for the client: 127.0.0.1:" + o.port + (o.direct != null ? " and " + o.direct : ""));
        log.info("Sniffer started: socks5://127.0.0.1:{}; start the client via scripts/sniff-session.sh --observe", o.port);
        runUntilClosed(feed, o.headless, () -> System.exit(0), socks);
    }

    // ---- replay ----

    private static void replay(Options o) throws Exception {
        if (o.positional.isEmpty()) {
            usage();
        }
        Path file = Path.of(o.positional.getFirst());
        List<Recording.PacketRecord> packets = Recording.readPackets(file);
        WorldFeed feed = new WorldFeed("recording " + file.getFileName());
        long base = System.nanoTime();
        double speed = o.speed;
        feed.setClock(() -> base + (long) ((System.nanoTime() - base) * speed));
        Thread player = Thread.ofPlatform().name("replay").daemon().start(() -> {
            try {
                for (Recording.PacketRecord r : packets) {
                    long at = base + r.nanos();
                    long wait = (long) ((at - feed.now()) / speed / 1_000_000);
                    if (wait > 0) {
                        Thread.sleep(wait);
                    }
                    Packet p = PacketCodec.decode(r.bytes());
                    if (r.up()) {
                        feed.onSent(p, at);
                    } else {
                        feed.onPacket(p, at);
                    }
                }
                feed.setState("Recording ended");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException e) {
                log.error("Recording cannot be played: {}", e.toString());
            }
        });
        feed.setState("Replaying " + file.getFileName() + (speed != 1 ? " ×" + speed : ""));
        runUntilClosed(feed, o.headless, () -> System.exit(0), player);
    }

    // ---- render ----

    private static void render(Options o) throws Exception {
        if (o.positional.isEmpty() || o.at < 0) {
            usage();
        }
        Path file = Path.of(o.positional.getFirst());
        WorldFeed feed = new WorldFeed("recording " + file.getFileName());
        long at = (long) (o.at * 1e9);
        for (Recording.PacketRecord r : Recording.readPackets(file)) {
            if (r.nanos() > at) {
                break;
            }
            Packet p = PacketCodec.decode(r.bytes());
            if (r.up()) {
                feed.onSent(p, r.nanos());
            } else {
                feed.onPacket(p, r.nanos());
            }
        }
        feed.setClock(() -> at);
        Path out = o.out.toString().endsWith(".png") ? o.out : Path.of("minimap.png");
        // a *window*.png output: the whole account view (map, cards, log), to check the layout
        java.awt.image.BufferedImage img = out.getFileName().toString().contains("window")
                ? MainWindow.snapshot(List.of(new MainWindow.Tab(feed, () -> { }, () -> "recording", n -> { })), 0, 1600, 1000)
                : MainWindow.renderMinimap(feed, 1000, 624);
        javax.imageio.ImageIO.write(img, "png", out.toFile());
        System.out.println(GameCheck.describe(feed.snapshot()));
        System.out.println("Saved: " + out);
    }

    // ---- common ----

    /** Shows the window (or logs summaries when headless) until the window is closed or {@code worker} ends. */
    private static void runUntilClosed(WorldFeed feed, boolean headless, Runnable stop, Thread worker) throws InterruptedException {
        if (!headless && !java.awt.GraphicsEnvironment.isHeadless()) {
            CountDownLatch closed = new CountDownLatch(1);
            MainWindow.open(feed, closed::countDown);
            closed.await();
            stop.run();
            worker.join(5_000);
            return;
        }
        while (worker.isAlive()) {
            worker.join(HEADLESS_SUMMARY_MS);
            log.info("{}. {}", feed.state(), GameCheck.describe(feed.snapshot()));
        }
    }

    /** Command-line options shared by the modes. */
    record Options(String account, Path vault, Path profile, boolean headless, int port, String direct, Path out,
                   double speed, double at, String fly, String go, boolean repairFree, int faction, String hunt,
                   String then, boolean logout, String repairAt, String config, int minutes, List<String> accounts,
                   List<String> positional) {

        static Options parse(List<String> args) {
            String account = null;
            List<String> accounts = new java.util.ArrayList<>();
            Path vault = VaultTool.DEFAULT_FILE;
            Path profile = Path.of("local", "client-profile.json");
            boolean headless = false;
            int port = 1080;
            String direct = null;
            Path out = Path.of("recordings");
            double speed = 1;
            double at = -1;
            String fly = null;
            String go = null;
            boolean repairFree = false;
            int faction = 0;
            String hunt = null;
            String then = null;
            boolean logout = false;
            String repairAt = null;
            String config = null;
            int minutes = 0;
            List<String> positional = new java.util.ArrayList<>();
            for (int i = 0; i < args.size(); i++) {
                switch (args.get(i)) {
                    case "--account" -> {
                        account = account == null ? args.get(i + 1) : account;
                        accounts.add(args.get(++i));
                    }
                    case "--vault" -> vault = Path.of(args.get(++i));
                    case "--profile" -> profile = Path.of(args.get(++i));
                    case "--headless" -> headless = true;
                    case "--port" -> port = Integer.parseInt(args.get(++i));
                    case "--direct" -> direct = args.get(++i);
                    case "--out" -> out = Path.of(args.get(++i));
                    case "--speed" -> speed = Double.parseDouble(args.get(++i));
                    case "--at" -> at = Double.parseDouble(args.get(++i));
                    case "--fly" -> fly = args.get(++i);
                    case "--go" -> go = args.get(++i);
                    case "--repair-free" -> repairFree = true;
                    case "--faction" -> faction = Integer.parseInt(args.get(++i));
                    case "--hunt" -> hunt = args.get(++i);
                    case "--then" -> then = args.get(++i);
                    case "--logout" -> logout = true;
                    case "--repair-at" -> repairAt = args.get(++i);
                    case "--config" -> config = args.get(++i);
                    case "--minutes" -> minutes = Integer.parseInt(args.get(++i));
                    default -> {
                        if (args.get(i).startsWith("--")) {
                            System.err.println("Unknown parameter: " + args.get(i));
                            System.exit(2);
                        }
                        positional.add(args.get(i));
                    }
                }
            }
            if (speed <= 0) {
                throw new IllegalArgumentException("--speed must be greater than 0");
            }
            return new Options(account, vault, profile, headless, port, direct, out, speed, at, fly, go, repairFree, faction,
                    hunt, then, logout, repairAt, config, minutes, List.copyOf(accounts), List.copyOf(positional));
        }
    }
}
