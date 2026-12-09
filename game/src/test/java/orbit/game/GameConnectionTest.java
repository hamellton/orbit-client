package orbit.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import orbit.auth.AuthException;
import orbit.auth.GameSession;
import orbit.auth.MapServers;
import orbit.protocol.Packet;
import orbit.protocol.gen.ChannelCloseRequest;
import orbit.protocol.gen.KeepAlive;
import orbit.protocol.gen.LegacyModule;
import orbit.protocol.gen.LoginRequest;
import orbit.protocol.gen.ProtocolVersion;
import orbit.protocol.gen.ReadyRequest;
import orbit.protocol.gen.ReloginCommand;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.protocol.gen.VersionRequest;
import org.junit.jupiter.api.Test;

class GameConnectionTest {

    private static final String READY = "2D 1920x1022 .root1.test";

    private static ConnectionSettings fast() {
        return new ConnectionSettings(orbit.auth.proxy.ProxyConnector.DIRECT, Duration.ofMillis(200), Duration.ZERO, true,
                Duration.ofSeconds(2), Duration.ofSeconds(2), List.of(Duration.ofMillis(50)), 3, Duration.ofSeconds(30));
    }

    /** Session source pointing at fake servers; map 12 lives on {@code other}. */
    private static final class Source implements SessionSource {
        final int port;
        final int otherPort;
        final AtomicInteger logins = new AtomicInteger();

        Source(int port, int otherPort) {
            this.port = port;
            this.otherPort = otherPort;
        }

        @Override
        public GameSession fresh() {
            int n = logins.incrementAndGet();
            return new GameSession("https://int1.example", "dosid", 166225758, "sess-" + n, 22, 1,
                    "127.0.0.1", port, "PC_CLIENT", "https://cdn.example/spacemap/xml/maps.php");
        }

        @Override
        public MapServers.Address serverForMap(GameSession s, int mapId) throws AuthException {
            if (mapId == 12) {
                return new MapServers.Address("127.0.0.1", otherPort);
            }
            throw new AuthException(AuthException.Reason.UNEXPECTED_PAGE, "unknown map");
        }
    }

    private static final class Listener implements GameListener {
        final List<Packet> packets = new CopyOnWriteArrayList<>();
        final List<String> states = new CopyOnWriteArrayList<>();

        @Override
        public void onPacket(Packet packet) {
            packets.add(packet);
        }

        @Override
        public void onState(State state, String reason) {
            states.add(state + ": " + reason);
        }
    }

    @Test
    void logsInSendsStartupAndKeepsAlive() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);

            // startup packets come ~1 s after login, like the client; keep-alives keep ticking meanwhile
            await(() -> gs.receivedOf(ReadyRequest.class).size() >= 2 && gs.receivedOf(KeepAlive.class).size() >= 3, 6);

            assertEquals(1, gs.policyRequests.get(), "policy is requested before connecting");
            assertEquals(0, gs.badHandshakes.get());
            assertEquals(VersionRequest.class, gs.received.get(0).getClass());
            assertEquals(ProtocolVersion.VERSION_HASH, ((VersionRequest) gs.received.get(0)).version);
            LoginRequest lr = (LoginRequest) gs.received.get(1);
            assertEquals(166225758, lr.userID);
            assertEquals("sess-1", lr.sessionID);
            assertEquals(ProtocolVersion.COMPRESSION, lr.version);
            assertEquals(22, lr.instanceId);
            assertTrue(lr.isMiniClient);
            List<ReadyRequest> ready = gs.receivedOf(ReadyRequest.class);
            assertEquals(2, ready.size());
            assertEquals(0, ready.get(0).readyType);
            assertEquals(2, ready.get(1).readyType);
            assertEquals(READY, ready.get(0).readyTypeStr);
            assertTrue(l.packets.stream().anyMatch(p -> p instanceof ShipInitializationCommand));
            assertTrue(l.states.stream().anyMatch(s -> s.startsWith("ONLINE")), l.states.toString());

            c.close();
            t.join(TimeUnit.SECONDS.toMillis(3));
            assertTrue(l.states.getLast().startsWith("STOPPED"), l.states.toString());
        }
    }

    @Test
    void aSilentServerMeansTheLinkIsGoneAndTheBotReconnects() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            // the fake server says nothing after the login, like a link that died without closing
            ConnectionSettings f = fast();
            ConnectionSettings quiet = new ConnectionSettings(f.proxy(), Duration.ofSeconds(10), Duration.ZERO, true,
                    f.connectTimeout(), f.loginTimeout(), f.backoff(), f.refreshAfter(), Duration.ofMillis(500));
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, quiet, StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);

            await(() -> gs.receivedOf(LoginRequest.class).size() >= 2, 6);
            assertTrue(l.states.stream().anyMatch(s -> s.startsWith("RECONNECTING") && s.contains("silent")), l.states.toString());
            assertEquals(1, src.logins.get(), "one lost link keeps the website session");
            c.close();
            t.join(3000);
        }
    }

    @Test
    void closedRightAfterComingInTheWaitsStartAnewWithAFreshLogin() throws Exception {
        // live 2026-11-16, a power cut: in game again, closed by the server a second later, then 60 s as a 4th failure
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.closeAfterLogin.set(3);
            ConnectionSettings f = fast();
            ConnectionSettings slowLater = new ConnectionSettings(f.proxy(), Duration.ofSeconds(10), Duration.ZERO, true,
                    f.connectTimeout(), f.loginTimeout(),
                    List.of(Duration.ofMillis(50), Duration.ofMillis(50), Duration.ofSeconds(5)), 3, f.silence());
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, slowLater, StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> gs.receivedOf(LoginRequest.class).size() >= 4, 3);
            assertTrue(src.logins.get() >= 4, "a fresh site login after each quick close: " + src.logins.get());
            c.close();
            t.join(3000);
        }
    }

    @Test
    void aWorldStandingStillAfterAFlightMeansAHungServer() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            // like ru1 on 2026-11-11: messages keep coming, nothing in the world moves, our flight goes nowhere
            gs.afterLogin = send -> Thread.ofVirtual().start(() -> {
                try {
                    for (int i = 0; i < 200; i++) {
                        LegacyModule lm = new LegacyModule();
                        lm.message = "0|A|BK|20";
                        send.accept(lm);
                        Thread.sleep(50);
                    }
                } catch (Exception e) {
                    // the bot hung up
                }
            });
            ConnectionSettings f = fast();
            ConnectionSettings hung = new ConnectionSettings(f.proxy(), Duration.ofSeconds(10), Duration.ZERO, true,
                    f.connectTimeout(), f.loginTimeout(), f.backoff(), f.refreshAfter(), Duration.ofSeconds(30),
                    Duration.ofMillis(600));
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, hung, StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> l.states.stream().anyMatch(s -> s.startsWith("ONLINE")), 5);
            Thread.sleep(200);
            assertEquals(1, gs.receivedOf(LoginRequest.class).size(), "standing still without a flight is no hang");
            c.send(new orbit.protocol.gen.MoveRequest());
            await(() -> gs.receivedOf(LoginRequest.class).size() >= 2, 6);
            assertTrue(l.states.stream().anyMatch(s -> s.startsWith("RECONNECTING") && s.contains("the world is not updating")),
                    l.states.toString());
            c.close();
            t.join(3000);
        }
    }

    @Test
    void followsReloginToAnotherServer() throws Exception {
        try (FakeGameServer a = new FakeGameServer(); FakeGameServer b = new FakeGameServer()) {
            a.afterLogin = send -> {
                ReloginCommand rc = new ReloginCommand();
                rc.mapID = 12;
                rc.delayInMillis = 10;
                send.accept(rc);
            };
            Source src = new Source(a.port(), b.port());
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);

            await(() -> !b.receivedOf(LoginRequest.class).isEmpty(), 5);
            assertEquals(1, src.logins.get(), "a server change keeps the website session");
            assertEquals("sess-1", b.receivedOf(LoginRequest.class).getFirst().sessionID);
            assertTrue(l.states.stream().anyMatch(s -> s.startsWith("CHANGING_SERVER")), l.states.toString());
            c.close();
            t.join(3000);
        }
    }

    @Test
    void mapChangeIsWarmClosesChannelAndAnswersJumpCpuNotice() throws Exception {
        try (FakeGameServer a = new FakeGameServer(); FakeGameServer b = new FakeGameServer()) {
            a.afterLogin = send -> {
                ReloginCommand rc = new ReloginCommand();
                rc.mapID = 12;
                send.accept(rc);
            };
            b.afterLogin = send -> {
                LegacyModule notice = new LegacyModule();
                notice.message = "0|7|HS";
                send.accept(notice);
            };
            List<StartupSequence.Context> contexts = new CopyOnWriteArrayList<>();
            Listener l = new Listener();
            GameConnection c = new GameConnection(new Source(a.port(), b.port()), l, fast(), (conn, ctx) -> {
                contexts.add(ctx);
                Thread.sleep(300); // the notice arrives before the UI is up; the answer must wait for LF|w
                LegacyModule flag = new LegacyModule();
                flag.message = "LF|w";
                conn.send(flag);
            });
            Thread t = Thread.ofVirtual().start(c::run);

            await(() -> b.receivedOf(LegacyModule.class).stream().anyMatch(m -> m.message.equals("JCPU|GET")), 6);
            List<String> legacy = b.receivedOf(LegacyModule.class).stream().map(m -> m.message).toList();
            assertEquals(List.of("LF|w", "JCPU|GET"), legacy, "answer only after the login flag");
            List<ChannelCloseRequest> closes = a.receivedOf(ChannelCloseRequest.class);
            assertEquals(1, closes.size(), "the client closes its channel on a relogin");
            assertTrue(closes.getFirst().close);
            assertEquals(2, contexts.size());
            assertTrue(contexts.get(0).firstConnect(), "first connection starts the client cold");
            assertFalse(contexts.get(1).firstConnect(), "after a map change the client UI already exists");
            c.close();
            t.join(3000);
        }
    }

    @Test
    void portalJumpOnSameServerRestartsWarmSequence() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.afterLogin = send -> {
                ShipInitializationCommand again = new ShipInitializationCommand();
                again.userName = "Tester";
                again.mapId = 2;
                send.accept(again);
            };
            List<StartupSequence.Context> contexts = new CopyOnWriteArrayList<>();
            GameConnection c = new GameConnection(new Source(gs.port(), 0), new Listener(), fast(),
                    (conn, ctx) -> contexts.add(ctx));
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> contexts.size() >= 2, 5);
            // each startup runs on its own thread, the jump's started right after the login's: on a busy machine
            // either may report first, so the two are found by what they are, not by their order
            assertEquals(1, contexts.stream().filter(StartupSequence.Context::firstConnect).count(),
                    "one cold start: " + contexts);
            assertTrue(contexts.stream().anyMatch(x -> x.portalJump() && !x.firstConnect()),
                    "and one warm start for the jump: " + contexts);
            assertEquals(1, gs.gameConnections.get(), "the jump stays on the same connection");
            c.close();
            t.join(3000);
        }
    }

    @Test
    void loggingInDeadShowsTheKillScreenAndRepairBringsTheShipBack() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.mode = FakeGameServer.Mode.DEAD;
            Listener l = new Listener();
            GameConnection c = new GameConnection(new Source(gs.port(), 0), l, fast(), (conn, ctx) -> { });
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> l.states.stream().anyMatch(st -> st.startsWith("DEAD")), 5);
            Thread.sleep(2_500); // longer than the login timeout of fast(): no reconnect while dead
            assertEquals(1, gs.gameConnections.get(), "stays connected on the kill screen");
            assertTrue(l.states.stream().anyMatch(st -> st.contains("Boss Kristallin")), l.states.toString());

            c.repair(orbit.protocol.gen.KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, 3);
            await(() -> l.states.stream().anyMatch(st -> st.startsWith("ONLINE")), 5);
            orbit.protocol.gen.KillScreenRepairRequest r = gs.receivedOf(orbit.protocol.gen.KillScreenRepairRequest.class).getFirst();
            assertEquals(orbit.protocol.gen.KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, r.selection.repairTypeValue);
            assertEquals("sess-1", r.requestModule.sessionID);
            assertEquals(3, r.requestModule.factionID);
            assertEquals("", r.requestModule.version, "as the client sends it");
            c.close();
            t.join(3000);
        }
    }

    @Test
    void outdatedProtocolStopsWithClearMessage() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.mode = FakeGameServer.Mode.OUTDATED;
            Listener l = new Listener();
            GameConnection c = new GameConnection(new Source(gs.port(), 0), l, fast(), StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);
            t.join(5000);
            assertTrue(!t.isAlive(), "connection must stop on an outdated protocol");
            String last = l.states.getLast();
            assertTrue(last.startsWith("STOPPED") && last.contains(orbit.protocol.ProtocolOutdatedException.MESSAGE), last);
            assertEquals(1, gs.gameConnections.get(), "no reconnect attempts");
            assertTrue(gs.receivedOf(LoginRequest.class).isEmpty(), "never logs in with an outdated protocol");
        }
    }

    @Test
    void rejectedLoginTriggersFreshWebsiteLogin() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.mode = FakeGameServer.Mode.REJECT_LOGIN;
            gs.rejectsLeft.set(1);
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);

            await(() -> l.states.stream().anyMatch(s -> s.startsWith("ONLINE")), 6);
            assertEquals(2, src.logins.get(), "stale session is replaced by a fresh login");
            List<LoginRequest> logins = gs.receivedOf(LoginRequest.class);
            assertEquals("sess-2", logins.getLast().sessionID);
            assertTrue(l.states.stream().anyMatch(s -> s.startsWith("RECONNECTING")), l.states.toString());
            c.close();
            t.join(3000);
        }
    }

    @Test
    void troubleSignsAreTold() {
        assertEquals("The server kicked me out of the game (KIK)", GameConnection.troubleOf("0|KIK"));
        assertEquals("Someone logged into the account from elsewhere (ERR 3)", GameConnection.troubleOf("0|ERR|3"));
        assertEquals("The server said: «Please stop botting»", GameConnection.troubleOf("0|A|STD|Please stop botting"));
        // a gate's countdown and notices (live 2026-11-15: « -=- 15 -=- » stopped the account)
        assertNull(GameConnection.troubleOf("0|A|STD| -=- 15 -=- "));
        assertNull(GameConnection.troubleOf("0|A|STD|-=- 0 -=-"));
        assertNull(GameConnection.troubleOf("0|A|STD|Eternal Blacklight Gate - Wave 1"), "EBG's wave line");
        assertNull(GameConnection.troubleOf("0|A|STD|Eternal Blacklight Gate - Wave 154"));
        assertNull(GameConnection.troubleOf("0|A|STD|Fiesta Gate - Wave 1"), "Fiesta's wave line (live 2026-12-09)");
        assertNull(GameConnection.troubleOf("0|A|STD|Fiesta Gate - Wave 18"));
        assertNull(GameConnection.troubleOf("0|A|STD|Fiesta Gate completed."));
        assertEquals("The server said: «Fiesta Gate - Wave 1 stop botting»",
                GameConnection.troubleOf("0|A|STD|Fiesta Gate - Wave 1 stop botting"), "more after it: a person's line");
        assertNull(GameConnection.troubleOf("0|A|STD|5 lives left"));
        assertNull(GameConnection.troubleOf("0|A|STD|Wave 12"));
        assertNull(GameConnection.troubleOf("0|A|STD|Gate completed."));
        assertEquals("The server said: «Wave 12 please stop»", GameConnection.troubleOf("0|A|STD|Wave 12 please stop"));
        // the usual lines: localized keys, rewards, a failed login (the client retries it), the logout
        assertEquals(null, GameConnection.troubleOf("0|A|STM|msg_pet_activated"));
        assertEquals(null, GameConnection.troubleOf("0|LM|ST|CRE|100|2000"));
        assertEquals(null, GameConnection.troubleOf("0|ERR|1"));
        assertEquals(null, GameConnection.troubleOf("0|A|STD|Server restarting..."), "a restart, not a person");
        assertEquals(true, GameConnection.restartOf("0|A|STD|Server restarting..."));
        assertEquals(false, GameConnection.restartOf("0|A|STD|Please stop botting"));
        assertEquals(null, GameConnection.troubleOf("0|l"));
    }

    @Test
    void aKickIsLoggedInAgainEveryTimeNeverGivenUp() throws Exception {
        // never stop, only stretch the waits
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.afterLogin = send -> {
                LegacyModule kick = new LegacyModule();
                kick.message = "0|KIK";
                send.accept(kick);
            };
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            c.kickWait(Duration.ofMillis(50));
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> gs.gameConnections.get() >= 5, 10);
            assertTrue(t.isAlive(), "five kicks: still logging in again");
            assertEquals(null, c.trouble());
            assertTrue(src.logins.get() >= 5, "each with a fresh site login");
            c.close();
            t.join(5000);
        }
    }

    @Test
    void aPlannedRefreshLogsInAgainAndGoesOn() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> l.states.stream().anyMatch(x -> x.startsWith("ONLINE")), 5);
            c.refresh();
            await(() -> gs.gameConnections.get() >= 2, 15);
            assertEquals(2, src.logins.get(), "a new site login by the saved session");
            assertTrue(t.isAlive());
            c.close();
            t.join(5000);
        }
    }

    @Test
    void aHeldConnectionWaitsWithoutLoggingInTillReleased() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            Thread t = Thread.ofVirtual().start(c::run);
            await(() -> l.states.stream().anyMatch(x -> x.startsWith("ONLINE")), 5);
            c.hold();
            Thread.sleep(1_500);
            assertEquals(1, gs.gameConnections.get(), "held: no new connection, the client has the game");
            assertEquals(1, src.logins.get());
            assertTrue(c.held());
            c.release();
            await(() -> gs.gameConnections.get() >= 2, 15);
            assertEquals(2, src.logins.get(), "released: a new site login by the saved session");
            assertTrue(t.isAlive());
            c.close();
            t.join(5000);
        }
    }

    @Test
    void aDoubleLoginStillStopsAtOnce() throws Exception {
        try (FakeGameServer gs = new FakeGameServer()) {
            gs.afterLogin = send -> {
                LegacyModule err = new LegacyModule();
                err.message = "0|ERR|41";
                send.accept(err);
            };
            Source src = new Source(gs.port(), 0);
            Listener l = new Listener();
            GameConnection c = new GameConnection(src, l, fast(), StartupSequence.minimal(READY));
            c.kickWait(Duration.ofMillis(50));
            Thread t = Thread.ofVirtual().start(c::run);
            t.join(5000);
            assertTrue(!t.isAlive(), "the connection ends");
            assertEquals(1, gs.gameConnections.get(), "someone else is in the account: no reconnect");
        }
    }

    private static void await(BooleanSupplier cond, int seconds) throws InterruptedException {
        long deadline = System.currentTimeMillis() + seconds * 1000L;
        while (!cond.getAsBoolean()) {
            if (System.currentTimeMillis() > deadline) {
                throw new AssertionError("timeout waiting for condition");
            }
            Thread.sleep(20);
        }
    }
}
