package orbit.app;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;
import orbit.protocol.Packet;
import orbit.protocol.gen.JumpInitiatedCommand;
import orbit.protocol.gen.ReloginCommand;
import orbit.protocol.gen.ShipDestroyedCommand;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.world.World;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What the window shows: the world model plus the connection state, fed by whichever source runs
 * (the bot's own connection, the sniffer in observer mode, or a recording).
 */
public final class WorldFeed {

    private static final Logger log = LoggerFactory.getLogger(WorldFeed.class);

    private final World world = new World();
    private final LootLog loot = new LootLog();
    private final AtomicLong packets = new AtomicLong();
    private final String mode;
    private volatile String state = "Starting";
    /** The server ended the session after a logout ({@code 0|l}). */
    private volatile boolean loggedOut;
    /** When the first ship initialisation arrived (session start), 0 before. */
    private volatile long sessionStart;
    /** When the session ended (logout, stop): its clock stops there; 0 while it runs. */
    private volatile long sessionEnd;
    /** What the bot is doing; set by the behaviour modules (stage 4–5), none yet. */
    private volatile String action;
    /** Time base of the model: real time, or the replay clock. */
    private volatile LongSupplier clock = System::nanoTime;
    private volatile orbit.bot.run.Stats stats;

    /** The running bot's counters (none in observer or replay mode). */
    public void setStats(orbit.bot.run.Stats s) {
        stats = s;
    }

    public orbit.bot.run.Stats stats() {
        return stats;
    }

    /** The window's statistics start here (its Reset button): rewards, counters and the clock from this moment. */
    private volatile WorldSnapshot.Rewards rewardsBase = WorldSnapshot.Rewards.NONE;
    private volatile orbit.bot.run.Stats statsBase;
    private volatile orbit.bot.run.Stats statsOf;

    /** The game's own last lines (rewards, the server's text) for the map's feed. */
    public java.util.List<orbit.world.World.GameNote> gameNotes() {
        return world.gameNotes();
    }

    /** The feed's clock (the world's nanoseconds). */
    public long nowNanos() {
        return now();
    }

    /** The rewards for the window and the session's results: since the session began or the last reset. */
    public WorldSnapshot.Rewards sessionRewards() {
        return snapshot().rewards().minus(rewardsBase);
    }

    /** The counters for the window: since the session began or the last reset ({@code null} without a bot). */
    public orbit.bot.run.Stats sessionStats() {
        orbit.bot.run.Stats s = stats;
        if (s == null) {
            return null;
        }
        return statsBase == null || statsOf != s ? s : s.since(statsBase);
    }

    /** The window's Reset statistics: its results and the session's clock count from now; the bot is untouched. */
    public void resetStatistics() {
        rewardsBase = snapshot().rewards();
        orbit.bot.run.Stats s = stats;
        statsBase = s == null ? null : s.copy();
        statsOf = s;
        if (sessionStart != 0) {
            sessionStart = now();
            sessionEnd = 0;
        }
    }

    /** Session length in hours (0 before the session starts). */
    public double sessionHours() {
        return sessionNanos() / 3.6e12;
    }

    /** How long the session has run (frozen once it ended), 0 before it started. */
    public long sessionNanos() {
        long since = sessionStart;
        if (since == 0) {
            return 0;
        }
        long end = sessionEnd;
        return Math.max(0, (end != 0 ? end : now()) - since);
    }

    private void endSession() {
        if (sessionStart != 0 && sessionEnd == 0) {
            sessionEnd = now();
        }
    }

    /** The session's results in one line (for the log). */
    public String summary() {
        return SessionSummary.text(sessionRewards(), sessionStats(), sessionHours());
    }

    private final String account;
    private long heatAt;

    /** Temporary: every NPC in sight with its place, one line each in {@code local/npc-heat.csv}. */
    private static void heat(WorldSnapshot w) {
        int map = w.hero().mapId();
        if (map <= 0) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        long t = System.currentTimeMillis() / 1000;
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.npc()) {
                sb.append(t).append(';').append(map).append(';').append(s.name()).append(';').append(s.x()).append(';')
                        .append(s.y()).append('\n');
            }
        }
        sb.append(t).append(';').append(map).append(";HERO;").append(w.hero().x()).append(';').append(w.hero().y()).append('\n');
        try {
            java.nio.file.Path f = java.nio.file.Path.of("local", "npc-heat.csv");
            java.nio.file.Files.createDirectories(f.toAbsolutePath().getParent());
            java.nio.file.Files.writeString(f, sb, java.nio.charset.StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (java.io.IOException e) {
            // a temporary help
        }
    }

    /** The map left by the last jump, until the ship appears on the next one. */
    private volatile int jumpedFrom;

    public WorldFeed(String mode) {
        this(mode, null);
    }

    /** @param account the account the window shows (its log lines only); {@code null} = all */
    public WorldFeed(String mode, String account) {
        this.mode = mode;
        this.account = account;
        LIVE.add(this);
    }

    /** The feeds of this program, e.g. for picking players seen by any running account. */
    private static final java.util.List<WorldFeed> LIVE = new java.util.concurrent.CopyOnWriteArrayList<>();

    public static java.util.List<WorldFeed> live() {
        return java.util.List.copyOf(LIVE);
    }

    /** A player this account saw (in the game, any map) and when. */
    public record SeenPlayer(String name, String clanTag, int factionId, int mapId, long atMillis) {
    }

    private final java.util.Map<String, SeenPlayer> seen = new java.util.concurrent.ConcurrentHashMap<>();
    private volatile long seenCheckedAt;

    /** Players seen in this program run, the latest first. */
    public java.util.List<SeenPlayer> seenPlayers() {
        return seen.values().stream().sorted(java.util.Comparator.comparingLong(SeenPlayer::atMillis).reversed())
                .toList();
    }

    private void rememberPlayers(long nanos) {
        if (nanos - seenCheckedAt < 1_000_000_000L) {
            return;
        }
        seenCheckedAt = nanos;
        WorldSnapshot w = world.snapshot(nanos);
        long now = System.currentTimeMillis();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.kind() == WorldSnapshot.ShipKind.PLAYER && s.id() != w.hero().id() && s.name() != null
                    && !s.name().isBlank()) {
                seen.put(s.name(), new SeenPlayer(s.name(), s.clanTag() == null ? "" : s.clanTag(), s.factionId(),
                        w.hero().mapId(), now));
            }
        }
    }

    public String account() {
        return account;
    }

    private volatile String server = "";

    public String server() {
        return server;
    }

    /** The account's server code ({@code int1}), for titles. */
    public void setServer(String s) {
        server = s == null ? "" : s;
    }

    private volatile java.util.function.Supplier<String> proxy = () -> "";
    private volatile boolean proxied;

    private volatile java.net.ProxySelector way;

    /**
     * What the window shows about the account's proxy ({@code SOCKS5 1.2.3.4:1080 · IP 5.6.7.8}) and the account's
     * network way for what the window itself downloads (the map pictures): its proxy, or none for a direct account.
     */
    public void setProxy(java.util.function.Supplier<String> describe, boolean viaProxy, java.net.ProxySelector way) {
        proxy = describe;
        proxied = viaProxy;
        this.way = way;
    }

    /** The account's network way ({@code null} before its first start). */
    public java.net.ProxySelector way() {
        return way;
    }

    /** The network line: through which proxy and from which IP, or directly from which IP. */
    public String proxyInfo() {
        return proxy.get();
    }

    /** True when the account goes through a proxy. */
    public boolean proxied() {
        return proxied;
    }

    /** {@code int1 · FREEMASON} once in game, {@code int1 · main} before (the account's name). */
    public String title() {
        String nick = snapshot().hero().name();
        String who = nick != null && !nick.isBlank() ? nick : account != null ? account : mode;
        return server.isEmpty() ? who : server + " · " + who;
    }

    /** Remember every NPC met with its map ({@link orbit.world.maps.NpcMaps}); the app turns it on, tests do not. */
    public static volatile boolean learnNpcMaps;

    private final DeluxeCalendar deluxe = new DeluxeCalendar();
    /** The game's own hangar answers and our cannon's shots (docs/CANNONS.md). */
    private final GameHangar hangar = new GameHangar();

    GameHangar hangar() {
        return hangar;
    }

    /** The game's Monthly Deluxe calendar of this account, fed by its packets. */
    public DeluxeCalendar deluxe() {
        return deluxe;
    }

    /** The last packets both ways, for the «Packets» window. */
    public PacketJournal journal() {
        return journal;
    }

    private final PacketJournal journal = new PacketJournal();
    private final MirrorCapture mirror = new MirrorCapture();

    /** The bot's login and live packets for a watching client («Watch»). */
    public MirrorCapture mirror() {
        return mirror;
    }

    private final MiniClientReward miniReward = new MiniClientReward();

    /** The downloadable client's login reward of this account, fed by its packets. */
    public MiniClientReward miniReward() {
        return miniReward;
    }

    public void onPacket(Packet p, long nanos) {
        journal.account(account());
        journal.add(false, p);
        miniReward.onPacket(p);
        mirror.incoming(p);
        deluxe.onPacket(p);
        if (learnNpcMaps && p instanceof orbit.protocol.gen.ShipCreateCommand c && c.npc) {
            orbit.world.maps.NpcMaps.shared().learn(world.snapshot(nanos).hero().mapId(), c.userName);
        }
        if (learnNpcMaps && p instanceof orbit.protocol.gen.AssetCreateCommand a && a.type != null && a.type.typeValue == 34
                && orbit.world.maps.GiverMaps.shared().learn(world.snapshot(nanos).hero().mapId())) {
            log.info("Quest giver {} available on {} — noted", a.userName,
                    MapCatalog.bundled().info(world.snapshot(nanos).hero().mapId()).name());
        }
        if (learnNpcMaps && p instanceof orbit.protocol.gen.AddOreCommand o && o.oreType != null) {
            orbit.world.maps.OreMaps.shared().learn(world.snapshot(nanos).hero().mapId(), o.oreType.typeValue);
        }
        packets.incrementAndGet();
        WorldSnapshot.Hero before = world.snapshot(nanos).hero();
        int heroBefore = before.id();
        world.apply(p, nanos);
        hangar.onPacket(p, nanos, heroBefore);
        if (learnNpcMaps && (p instanceof orbit.protocol.gen.QuestInitializationCommand
                || p instanceof orbit.protocol.gen.QuestInfoCommand || p instanceof orbit.protocol.gen.QuestListCommand)) {
            orbit.world.QuestCatalog.shared().note(world.snapshot(nanos).quests()); // for the Quests tab
        }
        if (learnNpcMaps && (p instanceof orbit.protocol.gen.MapAddPOICommand
                || p instanceof orbit.protocol.gen.AssetCreateCommand)) {
            MapFeatures.shared().note(world.snapshot(nanos)); // obstacles and stations for the Zones tab
        }
        rememberPlayers(nanos);
        if (learnNpcMaps && nanos - heatAt > 5_000_000_000L) {
            heatAt = nanos;
            heat(world.snapshot(nanos)); // temporary: where the NPCs stand (to draw the zones by)
        }
        loot.flush(nanos, false);
        if (p instanceof orbit.protocol.gen.LegacyModule lm) {
            loot.legacy(lm.message, nanos);
        } else if (p instanceof orbit.protocol.gen.AttributeCreditsUpdateCommand) {
            loot.compare(before, world.snapshot(nanos).hero());
        }
        if (sessionStart == 0 && (p instanceof ShipInitializationCommand || p instanceof orbit.protocol.gen.KillScreenPostCommand)) {
            sessionStart = nanos;
        }
        logEvent(p, heroBefore);
    }

    /** Events worth a line in the window's log; the state line follows them in observer and replay modes. */
    private void logEvent(Packet p, int heroId) {
        MapCatalog maps = MapCatalog.bundled();
        switch (p) {
            case ShipInitializationCommand si -> {
                String where = maps.info(si.mapId).name();
                log.info("Ship {} on map {} ({}/{})", si.userName, where, si.x / 100, si.y / 100);
                // no portal is learned as the way back from where the ship arrived: a portal does not always have one
                // (the three 4-5 portals to 5-1: none back, the guess sent the ship to them again and again, 2026-11-26)
                jumpedFrom = 0;
                if (!mode.startsWith("bot")) {
                    state = "In game: " + where;
                }
            }
            case JumpInitiatedCommand j -> {
                log.info("Jump to map {}", maps.info(j.mapId).name());
                // through a portal the data does not know (5-2 → 5-1, live 2026-11-12): remember where it leads
                WorldSnapshot ws = world.snapshot(now());
                WorldSnapshot.Hero hh = ws.hero();
                jumpedFrom = hh.mapId();
                if (orbit.config.GateCatalog.instanced(hh.mapId()) || orbit.config.GateCatalog.instanced(j.mapId)) {
                    break; // a gate's portals are placed anew each time: nothing to learn
                }
                ws.portals().values().stream()
                        .filter(g -> Math.hypot(g.x() - hh.x(), g.y() - hh.y()) <= 600)
                        .min(java.util.Comparator.comparingDouble(g -> Math.hypot(g.x() - hh.x(), g.y() - hh.y())))
                        .ifPresent(g -> {
                            if (maps.learn(hh.mapId(), g.x(), g.y(), j.mapId, g.factionId())) {
                                log.info("Remembered portal: {} ({}/{}) leads to {}", maps.info(hh.mapId()).name(),
                                        g.x() / 100, g.y() / 100, maps.info(j.mapId).name());
                            }
                        });
            }
            // a gate's or event map's portal by its type, by the known portal types
            case orbit.protocol.gen.JumpgateCreateCommand jg when orbit.world.maps.PortalTypes.gate(jg.designId) != null
                    && world.snapshot(now()).hero().mapId() > 0 ->
                    log.debug("Portal at {} on {}: {}/{}", orbit.world.maps.PortalTypes.gate(jg.designId),
                            maps.info(world.snapshot(now()).hero().mapId()).name(), jg.x / 100, jg.y / 100);
            // other types without a company: newer gates and events the known portal list lacks (300, 304, 307, 55 on 3-1)
            case orbit.protocol.gen.JumpgateCreateCommand jg when jg.factionId == 0 && jg.designId != 1
                    && maps.portalNear(world.snapshot(now()).hero().mapId(), jg.x, jg.y, 400) == null
                    && world.snapshot(now()).hero().mapId() > 0 ->
                    log.debug("Gate or event portal (type {}) to {}: {}/{}", jg.designId,
                            maps.info(world.snapshot(now()).hero().mapId()).name(), jg.x / 100, jg.y / 100);
            case orbit.protocol.gen.JumpgateCreateCommand jg when maps.portalNear(
                    world.snapshot(now()).hero().mapId(), jg.x, jg.y, 400) == null && world.snapshot(now()).hero().mapId() > 0 ->
                    log.info("Unnamed portal at {}: {}/{} (company {}, type {}) — will learn where it leads after the jump",
                            maps.info(world.snapshot(now()).hero().mapId()).name(), jg.x / 100, jg.y / 100, jg.factionId,
                            jg.designId);
            // a base's HQ, refinery and repair dock with their company: where the ship can repair safely
            case orbit.protocol.gen.AssetCreateCommand a when a.type != null
                    && java.util.Set.of(46, 47, 50, 51, 52, 53, 54).contains((int) a.type.typeValue) -> {
                int mine = world.snapshot(now()).hero().factionId();
                log.info("Station {} on {}: {} ({}/{})", a.userName, maps.info(world.snapshot(now()).hero().mapId()).name(),
                        a.factionId == 0 ? "shared" : a.factionId == mine ? "own" : "foreign, company " + a.factionId,
                        a.posX / 100, a.posY / 100);
            }
            case orbit.protocol.gen.LegacyModule m when "0|l".equals(m.message) -> {
                loggedOut = true;
                endSession();
                log.info("Server ended the session (logout)");
            }
            case orbit.protocol.gen.KillScreenPostCommand k -> {
                WorldSnapshot.Death d = world.snapshot(now()).death();
                log.warn("Ship destroyed ({}). Options: {}", k.killerName, d == null ? "—"
                        : d.options().stream().map(o -> o.button() + (o.price() > 0 ? " for " + o.price() : "")
                                + (o.cooldownSeconds() > 0 ? " in " + o.cooldownSeconds() + " s" : "")).toList());
                if (!mode.startsWith("bot")) {
                    state = "Ship destroyed";
                }
            }
            case ReloginCommand r -> log.info("Moving to map {} (other server)", maps.info(r.mapID).name());
            case ShipDestroyedCommand d when d.destroyedUserId == heroId && heroId != 0 -> {
                log.warn("Ship destroyed");
                if (!mode.startsWith("bot")) {
                    state = "Ship destroyed";
                }
            }
            default -> {
            }
        }
    }

    public void onSent(Packet p, long nanos) {
        journal.add(true, p);
        mirror.outgoing(p);
        world.applyOutgoing(p, nanos);
    }

    private volatile String alert;
    private volatile long alertAt;
    private volatile boolean alertStopped;

    /** A sign of trouble that stopped the account (docs/PLAN.md, the box check): the window shows it once. */
    public void alert(String why) {
        alertStopped = true;
        alert = why;
        alertAt = System.nanoTime();
        state = "Stopped: " + why;
    }

    /** A warning the window shows once; the account goes on (docs/PLAN.md, proxies: the proxy's country changed). */
    public void warn(String why) {
        alertStopped = false;
        alert = why;
        alertAt = System.nanoTime();
    }

    /** The last alert stopped the account ({@link #alert}), not only warned ({@link #warn}). */
    public boolean alertStopped() {
        return alertStopped;
    }

    /** The last alert, or {@code null}. */
    public String alertText() {
        return alert;
    }

    /** When the last alert came ({@link System#nanoTime}), 0 if none: tells a new one from one shown. */
    public long alertAt() {
        return alertAt;
    }

    public void setState(String state) {
        this.state = state;
    }

    private volatile orbit.auth.Skylab.Info skylab;

    private volatile Runnable refreshInfo;

    /** What the window's Refresh does: the lab asked at once, the Skylab read at once ({@code null} not in game). */
    public Runnable refreshInfo() {
        return refreshInfo;
    }

    public void setRefreshInfo(Runnable r) {
        this.refreshInfo = r;
    }

    /** The pilot's name on the website ({@code null} or giving {@code null}: not logged in on the site yet). */
    private volatile java.util.function.Supplier<orbit.auth.PilotName> renamer;

    public orbit.auth.PilotName renamer() {
        var r = renamer;
        return r == null ? null : r.get();
    }

    public void setRenamer(java.util.function.Supplier<orbit.auth.PilotName> r) {
        this.renamer = r;
    }

    /** The account's Skylab as the website showed it last ({@code null} not read yet). */
    public orbit.auth.Skylab.Info skylab() {
        return skylab;
    }

    public void setSkylab(orbit.auth.Skylab.Info info) {
        this.skylab = info;
    }

    /**
     * Why the account is out of the game while it runs (the status dot, docs/UI.md «Status colours»): {@code null} none
     * told — a ship change, a map change or a login under way, «stuck» once that lasts {@link #STUCK_NANOS}.
     */
    public enum Away {
        /** Waiting its turn to log in (the login queue): part of the start. */
        STARTING,
        /** Out by plan: a break or rest of the schedule, a module's rest, the wait for the bot update. */
        PLANNED,
        /** The login is tried again after a failed one: a connection matter. */
        RETRY,
        /** Something to look at (an error in its config). */
        PROBLEM
    }

    /** Out of the game this long with no reason told (no connection matter, no plan): the account is stuck. */
    public static final long STUCK_NANOS = 5 * 60_000_000_000L;
    private volatile Away away;
    private volatile long outSince;

    public Away away() {
        return away;
    }

    /** Sets why the account is out ({@code null} = none); the «out of the game» clock starts again. */
    public void setAway(Away a) {
        away = a;
        outSince = 0;
    }

    /**
     * Out of the game for how long, as seen by the callers each second: {@code inGame} restarts the clock, else it runs
     * from the first call that found the account out (or the last {@link #setAway}).
     */
    public long outNanos(boolean inGame, long now) {
        if (inGame) {
            outSince = 0;
            return 0;
        }
        long since = outSince;
        if (since == 0) {
            outSince = now;
            return 0;
        }
        return now - since;
    }

    private volatile boolean linkLost;

    /** The connection dropped and is being restored (until the ship is in game again). */
    public boolean linkLost() {
        return linkLost;
    }

    public void setLinkLost(boolean lost) {
        linkLost = lost;
    }

    public String state() {
        return state;
    }

    /** A new login is about to start: the last one's logout and clock no longer count. */
    public void newSession() {
        away = null;
        outSince = 0;
        loggedOut = false;
        endedByItself = false;
        sessionStart = 0;
        sessionEnd = 0;
        // a new session's results from nothing: the world's rewards run on over the account's stay
        rewardsBase = snapshot().rewards();
        statsBase = null;
        statsOf = null;
    }

    /**
     * The same session goes on with a new login (a ship change: logout, the site, login): its clock runs on from
     * the first login, only the logout is forgotten.
     */
    public void resumeSession() {
        loggedOut = false;
        sessionEnd = 0;
    }

    /** The account was stopped: not in game any more, whatever the last packets said. */
    public void stopped() {
        loggedOut = true;
        linkLost = false;
        away = Away.PLANNED; // out of the game by a stop: no longer «logging in», never «stuck»
        endSession();
    }

    public boolean loggedOut() {
        return loggedOut;
    }

    private volatile boolean endedByItself;

    /** The bot ended its session itself as planned (its module done, its limits): an ordinary end, no alarm. */
    public void endedByItself() {
        endedByItself = true;
    }

    /** The session ended as planned: a logout the server confirmed, or the bot's own end. */
    public boolean endedCleanly() {
        return loggedOut || endedByItself;
    }

    /** {@link #now()} when the session started, 0 before the ship is known. */
    public long sessionStartNanos() {
        return sessionStart;
    }

    private volatile orbit.bot.run.BotRunner runner;

    /** The bot driving this ship now, for the map's orders ({@code null}: none). */
    public void setRunner(orbit.bot.run.BotRunner r) {
        runner = r;
    }

    public orbit.bot.run.BotRunner runner() {
        return runner;
    }

    public void setAction(String action) {
        this.action = action;
    }

    /** Current bot action, or a note when the bot does not control the ship. */
    public String action() {
        String a = action;
        if (a != null) {
            return a;
        }
        if (!mode.startsWith("bot")) {
            return "Player in control";
        }
        if (loggedOut) {
            return "Not in game";
        }
        return stats != null ? "Waiting" : "Only keeps the connection";
    }

    public String mode() {
        return mode;
    }

    public long packets() {
        return packets.get();
    }

    public void setClock(LongSupplier clock) {
        this.clock = clock;
    }

    public long now() {
        return clock.getAsLong();
    }

    /** The server has sent all zones of the current map ({@link World#zonesReady}). */
    public boolean zonesReady() {
        return world.zonesReady();
    }

    /** The world as of now (by the feed's clock). */
    public WorldSnapshot snapshot() {
        return world.snapshot(now());
    }
}
