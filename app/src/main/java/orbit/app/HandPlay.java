package orbit.app;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import orbit.auth.GameSession;
import orbit.auth.proxy.ProxyRoute;
import orbit.bot.run.BotRunner;
import orbit.game.GameConnection;
import orbit.sniffer.HandRelay;
import orbit.sniffer.Upstream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * «Play by hand» (docs/PLAN.md): the account's game handed to the official client and back, no
 * logout. The bot is paused and its connection let go ({@link GameConnection#hold}); the client starts with the same site
 * session ({@code --url} the game page, {@code --dosid}, its own profile folder), its site and game traffic through a
 * relay on loopback and out by the account's proxy (never direct when the account has one); the game packets go to the
 * account's window (map, «Packets») and to a recording. When the client is closed the bot logs in again and goes on.
 */
public final class HandPlay {

    private static final Logger LOG = LoggerFactory.getLogger(HandPlay.class);

    /** What the hand play needs of a running account. */
    record Handle(Supplier<GameConnection> conn, Supplier<BotRunner> runner, ProxyRoute route, WorldFeed feed) {
    }

    private static final Map<String, Handle> ACCOUNTS = new ConcurrentHashMap<>();
    private static final Map<String, Process> PLAYING = new ConcurrentHashMap<>();

    /**
     * The game ports the client's Flash sockets come to: the ten of the session's port — a cluster's game servers sit on one
     * ten (seen: GE1 cluster 22 on 6003–6007, ru1 68 on 6021–6022, instance 277 on 6071–6073, instance 502 on 6101–6103, 574 on
     * 6111–6112), and a map change takes the client to another of them.
     */
    static List<Integer> gamePorts(int sessionPort) {
        int base = sessionPort > 0 ? sessionPort / 10 * 10 : 6000;
        List<Integer> out = new ArrayList<>();
        for (int p = base; p < base + 10; p++) {
            out.add(p);
        }
        return out;
    }

    private HandPlay() {
    }

    static void register(String account, Supplier<GameConnection> conn, Supplier<BotRunner> runner, ProxyRoute route,
                         WorldFeed feed) {
        ACCOUNTS.put(account, new Handle(conn, runner, route, feed));
    }

    /** The account's game connection now ({@code null} when it does not run in this program). */
    static GameConnection connection(String account) {
        Handle h = ACCOUNTS.get(account);
        return h == null ? null : h.conn().get();
    }

    /** The account can be handed over (it runs in this program). */
    public static boolean available(String account) {
        return account != null && ACCOUNTS.containsKey(account);
    }

    /** The account is played by hand now. */
    public static boolean active(String account) {
        return account != null && PLAYING.containsKey(account);
    }

    /**
     * The official client is on this machine: the macOS app or the Windows install of the same client (the open
     * DarkOrbit Client project on GitHub; there is none for Linux) — without it the window shows no «Client» menu (2026-11-27:
     * on a Linux test server «Watch» only said the app was not found).
     */
    public static boolean clientAvailable() {
        return clientApp() != null;
    }

    /**
     * The client's program: {@code ORBIT_CLIENT_APP} (the program, or the macOS {@code .app}), else the one the user pointed
     * to («Locate client…»), else the macOS app next to the project or in Applications, else where {@link ClientSetup}
     * installs it (macOS {@code ~/Applications}, Windows {@code %LOCALAPPDATA%\Programs\darkorbit-client} — the installer's
     * own place for one user, Linux an AppImage in {@code ~/.local/share/orbit-client}).
     */
    static Path clientApp() {
        List<Path> tries = new ArrayList<>();
        String env = System.getenv("ORBIT_CLIENT_APP");
        if (env != null && !env.isBlank()) {
            tries.add(Path.of(env));
        }
        Path chosen = ClientSetup.chosen();
        if (chosen != null) {
            tries.add(chosen);
        }
        tries.add(Path.of("..", "DO Client", "DarkOrbit Client.app"));
        tries.add(Path.of("/Applications", "DarkOrbit Client.app"));
        for (ClientSetup.Os os : ClientSetup.Os.values()) {
            tries.add(ClientSetup.place(os)); // where «Install client» puts it (and the Windows installer's own place)
        }
        for (Path p : tries) {
            Path program = program(p);
            if (program != null) {
                return program.toAbsolutePath().normalize();
            }
        }
        return null;
    }

    /** The program to start for a client path: a macOS {@code .app}'s own program inside it, else the file itself. */
    static Path program(Path p) {
        if (Files.isDirectory(p)) {
            Path inside = p.resolve("Contents").resolve("MacOS").resolve("DarkOrbit Client");
            return Files.isRegularFile(inside) ? inside : null;
        }
        return Files.isRegularFile(p) ? p : null;
    }

    /**
     * Hands the game to the official client. {@code status} hears the steps and the end (Russian, for the window); the
     * call returns once the client is started or it could not be.
     */
    public static synchronized void start(String account, Consumer<String> status) {
        Handle h = ACCOUNTS.get(account);
        if (h == null) {
            status.accept(I18n.t("this account is not run by the bot in this program"));
            return;
        }
        if (PLAYING.containsKey(account)) {
            status.accept(I18n.t("you are already playing by hand — close the client or press «Back to the bot»"));
            return;
        }
        GameConnection conn = h.conn().get();
        GameSession session = conn == null ? null : conn.session();
        if (session == null || session.dosid() == null || session.host() == null) {
            status.accept(I18n.t("no game session — the bot has to log in first"));
            return;
        }
        if (!PLAYING.isEmpty() || !WATCHING.isEmpty()) {
            status.accept(I18n.t("the client is already open for another account (the game ports are shared) — close it first"));
            return;
        }
        Path app = clientApp();
        if (app == null) {
            status.accept(I18n.t("DarkOrbit Client not found (set ORBIT_CLIENT_APP)"));
            return;
        }
        List<Integer> ports = gamePorts(session.gamePort());
        for (int port : ports) {
            if (!free(port)) {
                status.accept(I18n.f("port {} is busy (is the sniffer running?) — close it and try again", port));
                return;
            }
        }
        HandRelay relay;
        Path dir = Path.of("recordings", "hand-" + account.replaceAll("[^\\w.-]", "_") + "-"
                + DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").format(LocalDateTime.now()));
        try {
            if (!h.route().direct()) {
                h.route().verify(); // a dead proxy: no client at all, never a direct one
            }
            // the host name, not an address looked up here: a proxied account's proxy resolves it (no local DNS query)
            String gameHost = session.gameHost();
            Upstream up = h.route().direct() ? Upstream.DIRECT
                    : (host, port) -> h.route().connector().open(host, port, 15_000);
            WorldFeed feed = h.feed();
            relay = new HandRelay(gameHost, ports, dir, up, (upstream, p, nanos) -> {
                if (upstream) {
                    feed.onSent(p, nanos);
                } else {
                    feed.onPacket(p, nanos);
                }
            });
        } catch (IOException | orbit.auth.AuthException | RuntimeException e) {
            status.accept(I18n.t("the relay did not start: ") + e.getMessage());
            return;
        }
        BotRunner runner = h.runner().get();
        if (runner != null) {
            runner.setPaused(true);
        }
        conn.hold();
        LOG.info("Play by hand: game handed to the official client, bot paused; recording — {}", dir);
        Process process;
        try {
            process = launch(app, account, relay.socksPort(), session);
        } catch (IOException e) {
            relay.close();
            conn.release();
            if (runner != null) {
                runner.setPaused(false);
            }
            status.accept(I18n.t("the client did not start: ") + e.getMessage());
            return;
        }
        PLAYING.put(account, process);
        status.accept(I18n.t("you are playing by hand — close the client and the bot goes on"));
        Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofPlatform().daemon().name("hand-" + account).start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            try {
                process.waitFor();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                relay.close();
                PLAYING.remove(account);
                GameConnection now = h.conn().get();
                if (now != null) {
                    now.release();
                }
                BotRunner r = h.runner().get();
                if (r != null) {
                    r.setPaused(false);
                }
                LOG.info("Play by hand: client closed — bot logs in again; recording — {}", dir);
                status.accept(I18n.t("the client is closed — the bot logs in again"));
            }
        });
    }

    /**
     * The official client with the account's site session ({@code --url} the game page, {@code --dosid}), its own profile
     * folder, the site through the relay's SOCKS5 port and the game hosts mapped to loopback.
     */
    static Process launch(Path app, String account, int socksPort, GameSession session) throws IOException {
        return launch(app, "client-profile-", account, socksPort, session, "internalMapRevolution");
    }

    /** @param app the client's program ({@link #clientApp}); {@code profilePrefix} the profile folder's name before the account; {@code action} the site page opened first */
    static Process launch(Path app, String profilePrefix, String account, int socksPort, GameSession session, String action)
            throws IOException {
        Path profile = Path.of("local", profilePrefix + account.replaceAll("[^\\w.-]", "_")).toAbsolutePath();
        List<String> cmd = List.of(app.toString(),
                "--proxy-server=socks5://127.0.0.1:" + socksPort,
                "--proxy-bypass-list=<-loopback>",
                "--host-resolver-rules=MAP *.prod.darkorbit.com 127.0.0.1",
                "--user-data-dir=" + profile,
                "--url=" + session.host() + "/indexInternal.es?action=" + action,
                "--dosid=" + session.dosid());
        boolean appImage = app.getFileName().toString().endsWith(".AppImage");
        if (appImage) {
            // the AppImage's own Chromium sandbox cannot start from inside the image (no setuid helper there)
            cmd = new ArrayList<>(cmd);
            cmd.add(1, "--no-sandbox");
        }
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD);
        pb.environment().remove("ELECTRON_RUN_AS_NODE");
        if (appImage) {
            pb.environment().put("APPIMAGE_EXTRACT_AND_RUN", "1"); // no FUSE needed (Ubuntu 24.04 has no libfuse2)
        }
        return pb.start();
    }

    private static final Map<String, Process> WATCHING = new ConcurrentHashMap<>();

    /** The account's bot is watched in the official client now. */
    public static boolean watching(String account) {
        return account != null && WATCHING.containsKey(account);
    }

    /**
     * «Watch» (docs/PLAN.md): the official client shows the bot's game and can change nothing.
     * The bot plays on, untouched; the client's game sockets meet the app's {@link MirrorServer} (the bot's login, then the
     * server's packets to the bot live, the client's own packets dropped), its site pages go through the account's proxy,
     * the game hosts refused there.
     */
    public static synchronized void watch(String account, Consumer<String> status) {
        Handle h = ACCOUNTS.get(account);
        if (h == null) {
            status.accept(I18n.t("this account is not run by the bot in this program"));
            return;
        }
        if (WATCHING.containsKey(account)) {
            status.accept(I18n.t("you are already watching — close the client"));
            return;
        }
        if (!PLAYING.isEmpty() || !WATCHING.isEmpty()) {
            status.accept(I18n.t("the client is already open for another account (the game ports are shared) — close it first"));
            return;
        }
        GameConnection conn = h.conn().get();
        GameSession session = conn == null ? null : conn.session();
        if (session == null || session.dosid() == null || session.host() == null || !h.feed().mirror().ready()) {
            status.accept(I18n.t("the bot is not in the game yet — wait for the login"));
            return;
        }
        Path app = clientApp();
        if (app == null) {
            status.accept(I18n.t("DarkOrbit Client not found (set ORBIT_CLIENT_APP)"));
            return;
        }
        List<Integer> ports = gamePorts(session.gamePort());
        for (int port : ports) {
            if (!free(port)) {
                status.accept(I18n.f("port {} is busy (is the sniffer running?) — close it and try again", port));
                return;
            }
        }
        HandRelay relay;
        MirrorServer mirror;
        try {
            if (!h.route().direct()) {
                h.route().verify();
            }
            Upstream up = h.route().direct() ? Upstream.DIRECT
                    : (host, port) -> h.route().connector().open(host, port, 15_000);
            relay = HandRelay.siteOnly(Path.of("recordings"), up);
            try {
                mirror = new MirrorServer(h.feed().mirror(), h.feed()::snapshot, ports);
            } catch (IOException e) {
                relay.close();
                throw e;
            }
        } catch (IOException | orbit.auth.AuthException | RuntimeException e) {
            status.accept(I18n.t("the mirror did not start: ") + e.getMessage());
            return;
        }
        Process process;
        try {
            process = launch(app, account, relay.socksPort(), session);
        } catch (IOException e) {
            relay.close();
            mirror.close();
            status.accept(I18n.t("the client did not start: ") + e.getMessage());
            return;
        }
        WATCHING.put(account, process);
        LOG.info("Watch: the official client shows the bot's game, client clicks do not reach the game");
        status.accept(I18n.t("you are watching the bot's game — the client's clicks go nowhere; close the client when done"));
        Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofPlatform().daemon().name("watch-" + account).start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            try {
                process.waitFor();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                relay.close();
                mirror.close();
                WATCHING.remove(account);
                LOG.info("Watch: client closed");
                status.accept(I18n.t("the client is closed"));
            }
        });
    }

    private static final Map<String, Process> SITES = new ConcurrentHashMap<>();

    /** The account's site is open in a client window now. */
    public static boolean siteOpen(String account) {
        return account != null && SITES.containsKey(account);
    }

    /**
     * «Account website» (docs/PLAN.md «Account website»): the account's site in the official client (it has
     * Flash for the hangar page) with the bot's site session, through the account's proxy; the bot goes on untouched. The
     * site's «Log out» is not let through ({@link orbit.sniffer.SiteGuard}), and the game page cannot reach the game servers
     * (their hosts are refused): a login there would throw the bot out. No game ports: several site windows at once.
     */
    public static synchronized void site(String account, Consumer<String> status) {
        Handle h = ACCOUNTS.get(account);
        if (h == null) {
            status.accept(I18n.t("this account is not run by the bot in this program"));
            return;
        }
        if (SITES.containsKey(account)) {
            status.accept(I18n.t("the site is already open — close its window"));
            return;
        }
        GameConnection conn = h.conn().get();
        GameSession session = conn == null ? null : conn.session();
        if (session == null || session.dosid() == null || session.host() == null) {
            status.accept(I18n.t("no site session — wait until the bot logs in"));
            return;
        }
        Path app = clientApp();
        if (app == null) {
            status.accept(I18n.t("DarkOrbit Client not found (set ORBIT_CLIENT_APP)"));
            return;
        }
        HandRelay relay;
        try {
            if (!h.route().direct()) {
                h.route().verify();
            }
            Upstream up = h.route().direct() ? Upstream.DIRECT
                    : (host, port) -> h.route().connector().open(host, port, 15_000);
            relay = HandRelay.siteOnly(Path.of("recordings"), up,
                    new orbit.sniffer.SiteGuard(Path.of("local", "site-guard.p12")));
        } catch (IOException | orbit.auth.AuthException | RuntimeException e) {
            status.accept(I18n.t("the site window did not start: ") + e.getMessage());
            return;
        }
        Process process;
        try {
            process = launch(app, "client-site-", account, relay.socksPort(), session, "internalStart");
        } catch (IOException e) {
            relay.close();
            status.accept(I18n.t("the client did not start: ") + e.getMessage());
            return;
        }
        SITES.put(account, process);
        LOG.info("Site: account site window open (site logout not skipped)");
        status.accept(I18n.t("the site is open — the bot keeps working; «Log out» on the site will not work, the game will not open there"));
        Map<String, String> ctx = org.slf4j.MDC.getCopyOfContextMap();
        Thread.ofPlatform().daemon().name("site-" + account).start(() -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            try {
                process.waitFor();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                relay.close();
                SITES.remove(account);
                LOG.info("Site: window closed");
                status.accept(I18n.t("the client is closed"));
            }
        });
    }

    /** Closes the account's site window. */
    public static void closeSite(String account) {
        Process p = SITES.get(account);
        if (p != null) {
            p.toHandle().descendants().forEach(ProcessHandle::destroy);
            p.destroy();
        }
    }

    /** Ends the watching: the client is closed. */
    public static void stopWatch(String account) {
        Process p = WATCHING.get(account);
        if (p != null) {
            p.toHandle().descendants().forEach(ProcessHandle::destroy);
            p.destroy();
        }
    }

    /** Ends the hand play: the client is closed, the bot logs in again. */
    public static void stop(String account) {
        Process p = PLAYING.get(account);
        if (p != null) {
            p.toHandle().descendants().forEach(ProcessHandle::destroy);
            p.destroy();
        }
    }

    private static boolean free(int port) {
        try (ServerSocket s = new ServerSocket()) {
            s.setReuseAddress(true);
            s.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), port));
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
