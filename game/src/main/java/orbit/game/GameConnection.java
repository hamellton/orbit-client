package orbit.game;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import orbit.auth.AuthException;
import orbit.auth.GameSession;
import orbit.auth.MapServers;
import orbit.net.Downstream;
import orbit.net.Frames;
import orbit.net.ProtocolException;
import orbit.protocol.Packet;
import orbit.protocol.PacketCodec;
import orbit.protocol.ProtocolOutdatedException;
import orbit.protocol.gen.ChannelCloseRequest;
import orbit.protocol.gen.KeepAlive;
import orbit.protocol.gen.KillScreenOptionTypeModule;
import orbit.protocol.gen.KillScreenPostCommand;
import orbit.protocol.gen.KillScreenRepairRequest;
import orbit.protocol.gen.LegacyModule;
import orbit.protocol.gen.LoginRequest;
import orbit.protocol.gen.LoginResponse;
import orbit.protocol.gen.Packets;
import orbit.protocol.gen.ProtocolVersion;
import orbit.protocol.gen.ReloginCommand;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.protocol.gen.UserSettingsCommand;
import orbit.protocol.gen.VersionCommand;
import orbit.protocol.gen.VersionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One account's connection to the game: policy request, handshake byte, version check, login,
 * startup packets, keep-alive, server changes ({@code ReloginCommand}) and reconnects.
 *
 * <p>{@link #run()} blocks until {@link #close()} or a fatal error; call it on a dedicated thread.
 */
public final class GameConnection implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(GameConnection.class);
    /** Legacy server command {@code CLIENT_SETTING} ("7") with the jump CPU part ("HS"). */
    private static final String CLIENT_SETTING_HS = "0|7|HS";
    /** The server ends the session after a logout ({@code ServerCommands.LOGOUT}). */
    private static final String LOGOUT = "0|l";
    /** Sent by the client right after its {@code ReadyRequest}s ({@code ServerCommands.LOGIN_FLAG}). */
    static final String LOGIN_FLAG = "LF|w";
    private static final byte[] POLICY_REQUEST = "<policy-file-request/>\0".getBytes(StandardCharsets.US_ASCII);

    private final SessionSource source;
    private final GameListener listener;
    private final ConnectionSettings settings;
    private final StartupSequence startup;
    private final Random random = new Random();
    private final AtomicBoolean closed = new AtomicBoolean();

    private volatile Socket socket;
    /** Website session of the current TCP session (for requests that repeat the login, e.g. a repair). */
    private volatile GameSession currentSession;
    private volatile OutputStream out;
    private volatile Thread runner;
    /** Incremented per TCP session; delayed sends of an old session are dropped. */
    private final AtomicInteger sessionSeq = new AtomicInteger();
    /** Whether a connection of this run already reached the game (the client UI would exist). */
    private boolean connectedBefore;
    /** {@code LF|w} sent in the current session: the client UI is up and handles server notices. */
    private volatile boolean loginFlagSent;
    /** A jump CPU notice arrived before {@code LF|w}; answered once the flag is sent. */
    private volatile boolean jumpCpuNoticePending;

    /** Raised inside a session when the server moves us to another map/server. */
    private record Relogin(int mapId, int delayMillis) {
    }

    /** The game closed the connection before the ship was initialised: the session is probably stale. */
    /** The client's texts for {@code LoginResponse.status} ({@code LoginResponseHandler.STATE2TEXT}). */
    static String loginStatus(int status) {
        return switch (status) {
            case LoginResponse.STATUS_Error -> "server error (Error)";
            case LoginResponse.STATUS_ShuttingDown -> "server is shutting down (ShuttingDown)";
            case LoginResponse.STATUS_InvalidData -> "invalid login data (InvalidData)";
            case LoginResponse.STATUS_WrongInstanceId -> "wrong instance (WrongInstanceId)";
            case LoginResponse.STATUS_WrongServer -> "wrong game server (WrongServer)";
            case LoginResponse.STATUS_InvalidSessionId -> "invalid session (InvalidSessionId)";
            case LoginResponse.STATUS_ShipIsDestroyed -> "ship destroyed (ShipIsDestroyed)";
            case LoginResponse.STATUS_PlayerIsLoggedOut -> "player logged out (PlayerIsLoggedOut)";
            case LoginResponse.STATUS_IPRestricted -> "login limit per IP (IPRestricted)";
            default -> "code " + status;
        };
    }

    /**
     * A sign of trouble from the server (a kick, a login from elsewhere, a typed message): the account stops, no
     * reconnect (docs/PLAN.md, stage 5, item 7).
     */
    private static final class Trouble extends IOException {
        private static final long serialVersionUID = 1L;
        private final boolean kick;

        Trouble(String message, boolean kick) {
            super(message);
            this.kick = kick;
        }
    }

    /**
     * A KIK is logged in again, never given up, the waits growing with the kicks of the last {@link #KICK_WINDOW_NS}
     * (and a little more, at random): common bots never stop after a disconnect either (kicks
     * live 2026-11-14 at 12:40, 14:25, 16:44 while the ship only waited and nobody was at the account).
     */
    static final java.util.List<Duration> KICK_WAITS = java.util.List.of(Duration.ofSeconds(20), Duration.ofMinutes(1),
            Duration.ofMinutes(5), Duration.ofMinutes(15));
    static final long KICK_WINDOW_NS = 30 * 60_000_000_000L;
    private final java.util.ArrayDeque<Long> kicks = new java.util.ArrayDeque<>();
    private java.util.List<Duration> kickWaits = KICK_WAITS;

    /** For tests: every wait before logging in again after a KIK. */
    void kickWait(Duration d) {
        kickWaits = java.util.List.of(d);
    }

    /** Asked for a planned new login: the session's drop is no failure. */
    private volatile boolean refreshAsked;

    /**
     * A planned new login, a common «refresh» (a usual period: every 40 min): the game connection is dropped and made
     * again after a site login by the saved session — the bot's memory goes on, it is the same program.
     */
    public void refresh() {
        if (closed.get() || socket == null) {
            return;
        }
        refreshAsked = true;
        closeSocket();
    }

    /** The hand play (docs/PLAN.md «Play by hand»): the connection let go without a logout, no login till released. */
    private volatile boolean holdAsked;
    private final Object holdLock = new Object();

    /**
     * Lets the game go to the official client: the socket is closed without a logout (the ship stays on its map, the
     * client logs in with the same site session) and nothing logs in again until {@link #release()}.
     */
    public void hold() {
        if (closed.get()) {
            return;
        }
        holdAsked = true;
        closeSocket();
    }

    /** The hand play is over: a login by the saved site session, as after a planned new login. */
    public void release() {
        synchronized (holdLock) {
            holdAsked = false;
            holdLock.notifyAll();
        }
    }

    /** The connection is let go to the official client. */
    public boolean held() {
        return holdAsked;
    }

    private void awaitRelease() throws InterruptedException {
        synchronized (holdLock) {
            while (holdAsked && !closed.get()) {
                holdLock.wait(1_000);
            }
        }
    }

    private volatile String trouble;

    /** Why the server's sign of trouble ended this connection for good, or {@code null}. */
    public String trouble() {
        return trouble;
    }

    /**
     * The client's legacy commands that mean trouble ({@code ServerCommands}, {@code ConnectionManager}): {@code KIK}
     * (kicked), {@code ERR|3} double login and {@code ERR|41} logged in twice (the client disconnects and shows
     * «doubleloggedin»), and {@code A|STD|<text>} — a server line in plain text, not a key of the client's
     * dictionary (never seen in hours of recordings; that is how a person writes). {@code null} when none.
     */
    static String troubleOf(String message) {
        if (message == null) {
            return null;
        }
        String[] a = message.split("\\|", -1);
        if (a.length < 2) {
            return null;
        }
        return switch (a[1]) {
            case "KIK" -> "The server kicked me out of the game (KIK)";
            case "ERR" -> a.length > 2 && ("3".equals(a[2]) || "41".equals(a[2]))
                    ? "Someone logged into the account from elsewhere (ERR " + a[2] + ")" : null;
            case "A" -> a.length > 3 && "STD".equals(a[2]) && !restartOf(message) && !gateNotice(message)
                    ? "The server said: «" + String.join("|", java.util.Arrays.copyOfRange(a, 3, a.length)) + "»" : null;
            default -> null;
        };
    }

    /**
     * The server's own notice of a restart ({@code A|STD|Server restarting...}, live 2026-11-13 05:30 on ru1): no
     * person's line, the game is back in minutes — the account waits {@link #RESTART_WAIT} and logs in again.
     */
    static boolean restartOf(String message) {
        if (message == null) {
            return false;
        }
        String m = message.toLowerCase(java.util.Locale.ROOT);
        return m.contains("|a|std|") && (m.contains("restart") || m.contains("shutdown") || m.contains("maintenance"));
    }

    /**
     * A galaxy gate's own notices in plain text (live 2026-11-15, GG α: {@code A|STD| -=- 15 -=- } five seconds in —
     * the account was stopped as for a person's line; other game logs seen: «-=- 0 -=-», «5 lives left», «Wave 4»,
     * «Gate completed.»): no person writes them.
     */
    static boolean gateNotice(String message) {
        if (message == null) {
            return false;
        }
        int i = message.toLowerCase(java.util.Locale.ROOT).indexOf("|a|std|");
        if (i < 0) {
            return false;
        }
        String text = message.substring(i + 7).strip();
        return GATE_NOTICE.matcher(text).matches();
    }

    private static final java.util.regex.Pattern GATE_NOTICE = java.util.regex.Pattern.compile(
            "(?i)-=-\\s*\\d+\\s*-=-|\\d+\\s+lives?\\s+left\\.?|wave\\s+\\d+\\.?|gate\\s+completed\\.?"
                    // a named gate's wave and end: EBG (live 2026-11-16: «Eternal Blacklight Gate - Wave 1» stopped the
                    // account as a person's line), Fiesta (live 2026-12-09: «Fiesta Gate - Wave 1» did the same) and any
                    // other gate the game names so
                    + "|[\\p{L} ]{1,40}\\s+gate\\s*-\\s*wave\\s*\\d+\\.?|[\\p{L} ]{1,40}\\s+gate\\s+completed\\.?");

    /** After a restart notice the game is tried again this much later (and a little more, at random). */
    static final Duration RESTART_WAIT = Duration.ofMinutes(5);
    /** A notice this recent explains a dropped connection. */
    private static final long RESTART_NOTICE_NS = 15 * 60_000_000_000L;
    private volatile long restartNotice;

    private static final class LoginRejected extends IOException {
        private static final long serialVersionUID = 1L;

        LoginRejected(String message) {
            super(message);
        }
    }

    public GameConnection(SessionSource source, GameListener listener, ConnectionSettings settings,
                          StartupSequence startup) {
        this.source = source;
        this.listener = listener;
        this.settings = settings;
        this.startup = startup;
    }

    Random random() {
        return random;
    }

    /** Sends one packet; ignored while not connected. */
    /** When the server last showed the world alive: a ship moved, appeared, left, shot; a box appeared. */
    private volatile long worldAliveNanos;
    /** When the bot last asked to fly. */
    private volatile long moveSentNanos;
    /** The last reconnect for a world standing still: not more often than {@link #STALL_GAP_NANOS}. */
    private long stallReconnectNanos = Long.MIN_VALUE / 2;
    /** An empty corner of a map can be quiet for long: at most one such reconnect in this time. */
    static final long STALL_GAP_NANOS = 10L * 60 * 1_000_000_000L;

    /**
     * Whether the server still takes the ship's moves. It answers a real move (one that goes somewhere) with the ship's
     * position ({@code BeaconCommand}) within about a second: the official client's recordings — at most 2.2 s over ~1 300
     * moves, the bot's healthy sessions at most 5.8 s. In a frozen session (live 2026-12-10/11, every case on one game
     * server) the server carries out the first move after the login, then holds the ship still, answers no move, offers
     * no portal and closes the connection about a minute later; the bot flew on blind meanwhile. A real move with no
     * position for {@link #FREEZE_NANOS} = frozen: a new connection at once (a moment after one, not more often than
     * {@link #FREEZE_GAP_NANOS}). Moves to the ship's own spot are not counted (the client sends them, the server does not
     * answer them: 47 s in a recording).
     */
    static final class MoveWatch {
        static final long FREEZE_NANOS = 12_000_000_000L;
        static final long FREEZE_GAP_NANOS = 30_000_000_000L;
        /** A move shorter than this is a click on the ship's own spot. */
        static final double REAL_MOVE = 100;
        private long pendingNanos;
        private long reconnectNanos = Long.MIN_VALUE / 2;

        void sent(orbit.protocol.gen.MoveRequest m, long now) {
            if (pendingNanos == 0
                    && Math.hypot(m.targetX - m.positionX, m.targetY - m.positionY) >= REAL_MOVE) {
                pendingNanos = now;
            }
        }

        /** The server told the ship's position, or a new ship (login, jump, repair): nothing waits. */
        void answered() {
            pendingNanos = 0;
        }

        /** Frozen now (and counted as the reconnect for it). */
        boolean frozen(long now) {
            if (pendingNanos == 0 || now - pendingNanos < FREEZE_NANOS || now - reconnectNanos < FREEZE_GAP_NANOS) {
                return false;
            }
            reconnectNanos = now;
            pendingNanos = 0;
            return true;
        }
    }

    private final MoveWatch moveWatch = new MoveWatch();

    static boolean worldEvent(Packet p) {
        return p instanceof orbit.protocol.gen.MoveCommand || p instanceof orbit.protocol.gen.ShipCreateCommand
                || p instanceof orbit.protocol.gen.ShipRemoveCommand || p instanceof orbit.protocol.gen.ShipDestroyedCommand
                || p instanceof orbit.protocol.gen.AttackLaserRunCommand || p instanceof orbit.protocol.gen.AttackHitCommand
                || p instanceof orbit.protocol.gen.AddBoxCommand || p instanceof ShipInitializationCommand;
    }

    /** Asked to fly, and since then nothing in the world for {@code stall}: the server hangs. */
    private void checkStall() throws IOException {
        long now = System.nanoTime();
        long alive = worldAliveNanos;
        if (moveSentNanos > alive && now - alive > settings.stall().toNanos() && now - stallReconnectNanos > STALL_GAP_NANOS) {
            stallReconnectNanos = now;
            throw new IOException("the world is not updating " + settings.stall().toSeconds() + " s");
        }
    }

    public void send(Packet p) {
        OutputStream o = out;
        if (o == null) {
            return;
        }
        if (p instanceof orbit.protocol.gen.MoveRequest m) {
            moveSentNanos = System.nanoTime();
            synchronized (moveWatch) {
                moveWatch.sent(m, moveSentNanos);
            }
        }
        byte[] bytes = PacketCodec.encode(p);
        log.debug("→ {}", p.getClass().getSimpleName());
        synchronized (this) {
            try {
                Frames.write(o, bytes);
            } catch (IOException e) {
                log.debug("Sending failed: {}", e.getMessage());
                closeSocket();
                return;
            }
        }
        listener.onSent(p);
        if (p instanceof LegacyModule lm && LOGIN_FLAG.equals(lm.message)) {
            loginFlagSent = true;
            if (jumpCpuNoticePending) {
                jumpCpuNoticePending = false;
                answerJumpCpuNotice(sessionSeq.get());
            }
        }
    }

    /** The website session of the current connection, or {@code null} before connecting. */
    public GameSession session() {
        return currentSession;
    }

    /**
     * Chooses a way back from the kill screen, as the client's {@code Killscreen} does: the option
     * and the login data again ({@code userID}, {@code sessionID}, faction; version empty).
     *
     * @param optionType {@code KillScreenOptionTypeModule} value offered in the kill screen
     * @param factionId  the hero's faction (1 MMO, 2 EIC, 3 VRU)
     */
    public void repair(int optionType, int factionId) {
        GameSession session = currentSession;
        if (session == null) {
            return;
        }
        KillScreenRepairRequest r = new KillScreenRepairRequest();
        r.selection = new KillScreenOptionTypeModule();
        r.selection.repairTypeValue = (short) optionType;
        r.requestModule = new LoginRequest();
        r.requestModule.userID = session.userId();
        r.requestModule.sessionID = session.sessionId();
        r.requestModule.factionID = (short) factionId;
        r.requestModule.version = "";
        r.requestModule.instanceId = 0;
        r.requestModule.isMiniClient = false;
        send(r);
    }

    public void sendKeepAlive() {
        KeepAlive k = new KeepAlive();
        k.MouseClick = false;
        send(k);
    }

    /** Closed for good (a stop, not a reconnect between two tries). */
    public boolean closed() {
        return closed.get();
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            closeSocket();
            Thread r = runner;
            if (r != null) {
                r.interrupt();
            }
        }
    }

    /** The server said nothing for the silence time: the link died, the site's session is still good. */
    static final class Silence extends IOException {
        Silence(String message) {
            super(message);
        }
    }

    /** When this connection got into the game ({@code 0} = not yet); a drop after a stable stay starts the waits anew. */
    private volatile long onlineAt;
    static final long STABLE_NS = 60_000_000_000L;

    /** Main loop: log in, stay online, follow server changes, reconnect on failures. */
    /**
     * The website is tried again no sooner than this: a Wi-Fi restart or the site's own trouble takes a minute
     * or two, knocking every few seconds helps nothing.
     */
    static final Duration SITE_RETRY_MIN = Duration.ofMinutes(1);

    private static Duration max(Duration a, Duration b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    public void run() {
        logContext = org.slf4j.MDC.getCopyOfContextMap();
        runner = Thread.currentThread();
        GameSession session = null;
        MapServers.Address server = null;
        int failures = 0;
        int maintenance = 0; // logins in a row that met the site's maintenance page
        try {
            while (!closed.get()) {
                if (holdAsked) {
                    // let go between two logins: wait here as well, the client has the game
                    awaitRelease();
                    session = null;
                    continue;
                }
                if (session == null) {
                    listener.onState(GameListener.State.AUTHENTICATING, "Site login");
                    try {
                        session = source.fresh();
                    } catch (AuthException e) {
                        if (!e.retryable()) {
                            throw e;
                        }
                        // a maintenance lasts half an hour or more: knock rarely, not every few seconds
                        Duration wait = e.reason() == AuthException.Reason.MAINTENANCE
                                ? ConnectionSettings.maintenanceWait(maintenance++, java.util.concurrent.ThreadLocalRandom.current())
                                : max(SITE_RETRY_MIN, settings.backoff(failures++));
                        String why = e.getMessage().replaceFirst("\\.$", "");
                        log.warn("Site login failed: {}. Retry in {}", why, spoken(wait));
                        // short, for the window: what and when the next try is
                        listener.onState(GameListener.State.RECONNECTING, why + " — retry at "
                                + java.time.LocalTime.now().plus(wait).withNano(0));
                        sleep(wait);
                        continue;
                    }
                    maintenance = 0;
                    server = new MapServers.Address(session.gameHost(), session.gamePort());
                }
                try {
                    Relogin relogin = serve(session, server);
                    if (relogin == null) {
                        continue; // closed by the user
                    }
                    failures = 0;
                    listener.onState(GameListener.State.CHANGING_SERVER, "Moving to map " + relogin.mapId());
                    try {
                        server = source.serverForMap(session, relogin.mapId());
                        log.info("Server asks to move to map {} — connecting to {}", relogin.mapId(), server);
                    } catch (AuthException e) {
                        // a fresh login reports the server of the current map
                        log.warn("Failed to get the map server {}: {} Will log in again.", relogin.mapId(), e.getMessage());
                        session = null;
                    }
                    sleep(Duration.ofMillis(Math.max(0, relogin.delayMillis())));
                } catch (Trouble e) {
                    long now = System.nanoTime();
                    while (!kicks.isEmpty() && now - kicks.peekFirst() > KICK_WINDOW_NS) {
                        kicks.removeFirst();
                    }
                    if (!e.kick || closed.get()) {
                        throw e;
                    }
                    kicks.addLast(now);
                    Duration base = kickWaits.get(Math.min(kicks.size() - 1, kickWaits.size() - 1));
                    Duration wait = base.plusMillis(
                            java.util.concurrent.ThreadLocalRandom.current().nextLong(0, base.toMillis() / 4 + 1));
                    log.warn("{} — re-entry in {} ({}th KIK in 30 min)", e.getMessage(), spoken(wait),
                            kicks.size());
                    listener.onState(GameListener.State.RECONNECTING, e.getMessage() + " — entry to "
                            + java.time.LocalTime.now().plus(wait).withNano(0));
                    session = null;
                    failures = 0;
                    sleep(wait);
                } catch (IOException | ProtocolException e) {
                    if (closed.get()) {
                        break;
                    }
                    if (holdAsked) {
                        log.info("Game handed to the client — waiting for it to close");
                        listener.onState(GameListener.State.RECONNECTING, "Playing by hand in the client");
                        awaitRelease();
                        if (closed.get()) {
                            break;
                        }
                        failures = 0;
                        log.info("Client closed — logging in again");
                        session = null;
                        continue;
                    }
                    if (refreshAsked) {
                        refreshAsked = false;
                        failures = 0;
                        Duration wait = Duration.ofMillis(
                                java.util.concurrent.ThreadLocalRandom.current().nextLong(2_000, 6_000));
                        log.info("Scheduled relog: logging in again in {}", spoken(wait));
                        listener.onState(GameListener.State.RECONNECTING, "Scheduled relog");
                        session = null;
                        sleep(wait);
                        continue;
                    }
                    // the last try reached the game: the drops before it are over (live 2026-11-16, a power cut: in
                    // game again, closed by the server a second later, then a 60 s wait as the 4th failure in a row)
                    boolean briefly = onlineAt != 0 && System.nanoTime() - onlineAt < STABLE_NS;
                    if (onlineAt != 0) {
                        failures = briefly ? 1 : 0;
                    }
                    Duration wait = settings.backoff(failures);
                    failures++;
                    if (restartNotice != 0 && System.nanoTime() - restartNotice < RESTART_NOTICE_NS) {
                        // the server is restarting: knocking every few seconds is no use and unlike a person
                        restartNotice = 0;
                        failures = 0;
                        wait = RESTART_WAIT.plusSeconds(java.util.concurrent.ThreadLocalRandom.current().nextInt(30, 180));
                        log.warn("Server is restarting. Login again in {}", spoken(wait));
                        listener.onState(GameListener.State.RECONNECTING, "Server restart — login in "
                                + java.time.LocalTime.now().plus(wait).withNano(0));
                        sleep(wait);
                        continue;
                    }
                    // closed right after coming in: the site's session is the likelier fault — a fresh login at once
                    boolean refresh = e instanceof LoginRejected || failures >= settings.refreshAfter()
                            || briefly && !(e instanceof Silence);
                    String why = e instanceof LoginRejected ? e.getMessage() : "Connection lost: " + e.getMessage();
                    log.warn("{}. Retry in {} s{}", why, wait.toSeconds(), refresh ? " s with a new site login" : "");
                    listener.onState(GameListener.State.RECONNECTING, why);
                    if (refresh) {
                        session = null;
                        failures = Math.min(failures, settings.backoff().size() - 1);
                    }
                    sleep(wait);
                }
            }
        } catch (Trouble e) {
            trouble = e.getMessage();
            log.error("Trouble sign: {} — stopping the account, no reconnect", e.getMessage());
            listener.onState(GameListener.State.STOPPED, e.getMessage());
            return;
        } catch (ProtocolOutdatedException e) {
            log.error("{}: {}", e.getMessage(), e.details());
            listener.onState(GameListener.State.STOPPED, e.getMessage());
            return;
        } catch (AuthException e) {
            log.error("Site login failed: {}", e.getMessage());
            listener.onState(GameListener.State.STOPPED, e.getMessage());
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            closeSocket();
        }
        listener.onState(GameListener.State.STOPPED, "Stopped");
    }

    /**
     * One TCP session. Returns the requested server change, or {@code null} when closed by the user.
     */
    private Relogin serve(GameSession session, MapServers.Address server) throws IOException, InterruptedException {
        onlineAt = 0;
        listener.onState(GameListener.State.CONNECTING, "Connecting to " + server);
        currentSession = session;
        if (settings.policyRequest()) {
            requestPolicy(server);
        }
        Socket s = new Socket();
        socket = s;
        if (closed.get()) {
            return null;
        }
        s.setTcpNoDelay(true);
        settings.proxy().connect(s, server.host(), server.port(), (int) settings.connectTimeout().toMillis());
        s.setSoTimeout((int) settings.loginTimeout().toMillis());
        InputStream in = new BufferedInputStream(s.getInputStream());
        out = new BufferedOutputStream(s.getOutputStream());

        synchronized (this) {
            out.write(0);
            out.flush();
        }
        VersionRequest vr = new VersionRequest();
        vr.version = ProtocolVersion.VERSION_HASH;
        send(vr);

        loginFlagSent = false;
        jumpCpuNoticePending = false;
        boolean compression = false;
        boolean shipReady = false;
        boolean dead = false;
        UserSettingsCommand userSettings = null;
        int seq = sessionSeq.incrementAndGet();
        synchronized (moveWatch) {
            moveWatch.answered(); // a new connection: no move of the old one waits
        }
        Thread keepAlive = null;
        Thread startupThread = null;
        try {
            while (!closed.get()) {
                byte[] payload;
                try {
                    payload = Frames.read(in);
                } catch (java.net.SocketTimeoutException e) {
                    if (shipReady) {
                        throw new Silence("the server is silent " + settings.silence().toSeconds() + " s");
                    }
                    throw new LoginRejected("The server did not accept the login within " + settings.loginTimeout().toSeconds() + " s");
                }
                if (payload == null) {
                    if (!shipReady) {
                        throw new LoginRejected("The server closed the connection during login");
                    }
                    throw new EOFException("the server closed the connection");
                }
                if (payload.length == 0) {
                    continue;
                }
                for (byte[] raw : Downstream.split(payload, compression)) {
                    Packet p;
                    try {
                        p = PacketCodec.decode(raw);
                    } catch (ProtocolException e) {
                        short id = Downstream.packetId(raw);
                        log.warn("Packet {} not parsed: {}", Packets.known(id) ? Packets.name(id) : "?" + id, e.getMessage());
                        continue;
                    }
                    if (!shipReady) {
                        log.debug("← {}", p.getClass().getSimpleName()); // the login exchange, for diagnosis
                    }
                    if (worldEvent(p)) {
                        worldAliveNanos = System.nanoTime();
                    } else if (shipReady && !dead) {
                        checkStall(); // the server talks (keep-alives, messages) but the world stands still
                    }
                    synchronized (moveWatch) {
                        if (p instanceof orbit.protocol.gen.BeaconCommand || p instanceof ShipInitializationCommand
                                || p instanceof KillScreenPostCommand || !shipReady || dead) {
                            moveWatch.answered();
                        } else if (moveWatch.frozen(System.nanoTime())) {
                            throw new IOException("the server takes no move of the ship (no position for "
                                    + MoveWatch.FREEZE_NANOS / 1_000_000_000L + " s after a move) — logging in again");
                        }
                    }
                    if (p instanceof VersionCommand vc) {
                        ProtocolOutdatedException.check(vc);
                        sendLogin(session);
                        compression = true;
                    } else if (p instanceof KillScreenPostCommand ks) {
                        // logged in dead, or destroyed now: no ship until a repair is chosen
                        dead = true;
                        shipReady = true;
                        s.setSoTimeout(0);
                        listener.onState(GameListener.State.DEAD, "Ship destroyed" + (ks.killerName.isBlank() ? "" : ": " + ks.killerName));
                    } else if (p instanceof ShipInitializationCommand && dead) {
                        // repaired on this connection: the ship is back, the client re-reports its UI
                        dead = false;
                        s.setSoTimeout((int) settings.silence().toMillis());
                        listener.onState(GameListener.State.ONLINE, "In game, ship restored");
                        if (startupThread != null) {
                            startupThread.interrupt();
                        }
                        loginFlagSent = false;
                        StartupSequence.Context ctx = new StartupSequence.Context(false, userSettings, true);
                        startupThread = Thread.ofVirtual().name("startup").start(withLogContext(() -> runStartup(ctx)));
                    } else if (p instanceof ShipInitializationCommand && startupThread != null) {
                        // portal jump to a map on the same server: the client re-sends its UI state at once
                        startupThread.interrupt();
                        loginFlagSent = false;
                        StartupSequence.Context ctx = new StartupSequence.Context(false, userSettings, true);
                        startupThread = Thread.ofVirtual().name("startup").start(withLogContext(() -> runStartup(ctx)));
                    } else if (p instanceof ShipInitializationCommand) {
                        shipReady = true;
                        onlineAt = System.nanoTime();
                        s.setSoTimeout((int) settings.silence().toMillis());
                        listener.onState(GameListener.State.ONLINE, "In game");
                    } else if (p instanceof UserSettingsCommand us) {
                        userSettings = us;
                    } else if (p instanceof LoginResponse lr && lr.status == LoginResponse.STATUS_ShipIsDestroyed) {
                        // logged in dead (live 2026-11-11: killed at a portal while logging out): the client keeps
                        // the connection, shows the kill screen and sends the repair on it (only the repair,
                        // keep-alives and closing are allowed then). A reconnect would meet the same answer.
                        log.info("Ship destroyed — waiting for a repair choice on this connection");
                        if (keepAlive == null) {
                            keepAlive = Thread.ofVirtual().name("keepalive").start(withLogContext(this::keepAliveLoop));
                        }
                    } else if (p instanceof LoginResponse lr && lr.status != LoginResponse.STATUS_Success) {
                        throw new LoginRejected("The server refused the login: " + loginStatus(lr.status));
                    } else if (p instanceof LoginResponse && startupThread == null) {
                        StartupSequence.Context ctx = new StartupSequence.Context(!connectedBefore, userSettings);
                        connectedBefore = true;
                        startupThread = Thread.ofVirtual().name("startup").start(withLogContext(() -> runStartup(ctx)));
                        keepAlive = Thread.ofVirtual().name("keepalive").start(withLogContext(this::keepAliveLoop));
                    } else if (p instanceof LegacyModule lm && restartOf(lm.message)) {
                        listener.onPacket(p);
                        if (restartNotice == 0 || System.nanoTime() - restartNotice > RESTART_NOTICE_NS) {
                            log.warn("Server announced a restart — after the drop I will wait {} min and log in again",
                                    RESTART_WAIT.toMinutes());
                        }
                        restartNotice = System.nanoTime();
                    } else if (p instanceof LegacyModule lm && troubleOf(lm.message) != null) {
                        listener.onPacket(p);
                        String[] parts = lm.message.split("\\|", -1);
                        throw new Trouble(troubleOf(lm.message), parts.length > 1 && "KIK".equals(parts[1]));
                    } else if (p instanceof LegacyModule lm && LOGOUT.equals(lm.message)) {
                        // the logout we asked for: the server ends the session, nothing to reconnect
                        listener.onPacket(p);
                        listener.onState(GameListener.State.STOPPED, "Logging out");
                        closed.set(true);
                        return null;
                    } else if (p instanceof LegacyModule lm && CLIENT_SETTING_HS.equals(lm.message)) {
                        if (loginFlagSent) {
                            answerJumpCpuNotice(seq);
                        } else {
                            jumpCpuNoticePending = true;
                        }
                    } else if (p instanceof ReloginCommand rc) {
                        listener.onPacket(p);
                        // the client closes its channel a few milliseconds later, before reconnecting
                        Thread.sleep(3 + random.nextInt(8));
                        ChannelCloseRequest close = new ChannelCloseRequest();
                        close.close = true;
                        send(close);
                        return new Relogin(rc.mapID, rc.delayInMillis);
                    }
                    listener.onPacket(p);
                }
            }
            return null;
        } finally {
            if (keepAlive != null) {
                keepAlive.interrupt();
            }
            if (startupThread != null) {
                startupThread.interrupt();
            }
            closeSocket();
        }
    }

    private void sendLogin(GameSession session) {
        LoginRequest lr = new LoginRequest();
        lr.userID = session.userId();
        lr.factionID = 0; // the client does not know its faction yet at this point
        lr.sessionID = session.sessionId();
        lr.version = ProtocolVersion.COMPRESSION;
        lr.instanceId = session.instanceId();
        lr.isMiniClient = session.isMiniClient();
        send(lr);
    }

    /**
     * The client answers the jump CPU notice ({@code 0|7|HS}) with a status query, always after its
     * own {@code LF|w}: 0.15–1.3 s later, sometimes up to 3.6 s (recordings of 2026-11-09).
     */
    private void answerJumpCpuNotice(int seq) {
        boolean slow = random.nextDouble() < 0.2;
        sendLater(seq, legacy("JCPU|GET"), slow ? 1_300 : 150, slow ? 3_600 : 1_300);
    }

    /** Sends {@code p} after a random pause unless the session has changed meanwhile. */
    private void sendLater(int seq, Packet p, int minMs, int maxMs) {
        Thread.ofVirtual().name("delayed-send").start(withLogContext(() -> {
            try {
                Thread.sleep(minMs + random.nextInt(maxMs - minMs + 1));
                if (sessionSeq.get() == seq) {
                    send(p);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
    }

    /** The log context (the account) of the thread that started the connection. */
    private volatile java.util.Map<String, String> logContext;

    /** {@code r} running with this connection's log context, so its lines go to the account's log. */
    private Runnable withLogContext(Runnable r) {
        java.util.Map<String, String> ctx = logContext;
        return () -> {
            if (ctx != null) {
                org.slf4j.MDC.setContextMap(ctx);
            }
            r.run();
        };
    }

    private static LegacyModule legacy(String message) {
        LegacyModule m = new LegacyModule();
        m.message = message;
        return m;
    }

    private void runStartup(StartupSequence.Context ctx) {
        try {
            startup.afterLogin(this, ctx);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            log.warn("Startup sequence interrupted: {}", e.toString());
        }
    }

    private void keepAliveLoop() {
        try {
            while (!Thread.currentThread().isInterrupted() && out != null) {
                long jitter = settings.keepAliveJitter().toMillis();
                Thread.sleep(settings.keepAlive().toMillis() + (jitter > 0 ? random.nextLong(jitter) : 0));
                sendKeepAlive();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Flash asks for a socket policy on a separate connection before connecting; do the same. */
    private void requestPolicy(MapServers.Address server) {
        try (Socket p = new Socket()) {
            settings.proxy().connect(p, server.host(), server.port(), (int) settings.connectTimeout().toMillis());
            p.setSoTimeout(5_000);
            p.getOutputStream().write(POLICY_REQUEST);
            p.getOutputStream().flush();
            InputStream in = p.getInputStream();
            int b;
            int n = 0;
            while ((b = in.read()) > 0 && n++ < 16_384) {
                // read the policy XML until the terminating zero byte or EOF
            }
        } catch (IOException e) {
            log.debug("Policy request failed: {}", e.getMessage());
        }
    }

    private void closeSocket() {
        out = null;
        Socket s = socket;
        socket = null;
        if (s != null) {
            try {
                s.close();
            } catch (IOException ignored) {
                // already closed
            }
        }
    }

    /** A duration in Russian words, such as 15 s or 4 min 12 s. */
    static String spoken(Duration d) {
        long s = Math.round(d.toMillis() / 1000.0);
        return s < 60 ? s + " s" : s / 60 + " min" + (s % 60 == 0 ? "" : " " + s % 60 + " s");
    }

    private void sleep(Duration d) throws InterruptedException {
        if (!d.isZero() && !closed.get()) {
            Thread.sleep(d.toMillis());
        }
    }
}
