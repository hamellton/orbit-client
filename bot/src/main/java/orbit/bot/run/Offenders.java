package orbit.bot.run;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The players who shot at the ship or killed it this session (the config's avoid-those-who-shot-or-killed option):
 * remembered by id and name for as long as the bot runs (deaths and reconnects included). While one is in sight
 * (or was, a short while ago) a circle of the config's radius round him is kept clear: no targets, no boxes, no way
 * through it ({@link orbit.bot.nav.Navigator#setAvoidedPlayers}); a ship inside such a circle flies out the other
 * way ({@link #escape}) and goes on working there. It never runs to a portal — that is {@link Flee}'s job.
 *
 * <p>Live 2026-11-12 on int1 (5-3): one player killed the palladium ship five times in nine minutes; the bot came
 * back to the same field each time.
 */
public final class Offenders {

    private static final Logger log = LoggerFactory.getLogger(Offenders.class);

    /** A remembered player out of sight is still avoided where he was seen last, this long. */
    static final long LAST_SEEN_NS = 20_000_000_000L;
    /** The ship leaves a circle to this far beyond its edge. */
    static final double OUT = 600;
    /** The way out is chosen again this often (the player moves). */
    static final long REPLAN_NS = 2_000_000_000L;

    private record Seen(String name, double x, double y, int map, long nanos) {
    }

    /** A circle to keep clear, for the window's map. */
    public record Circle(String name, double x, double y, double radius) {
    }

    /** What {@link #circles} gave last, for another thread (the window). */
    private volatile List<Circle> shown = List.of();

    private final BotContext ctx;
    private final Set<Integer> ids = new java.util.HashSet<>();
    private final Set<String> names = new java.util.HashSet<>();
    private final Map<Integer, Seen> seen = new HashMap<>();
    private boolean deathTaken;
    private long escapePlannedAt = Long.MIN_VALUE / 2;
    private String near = "";
    /**
     * What was last told and when: on a circle's edge the ship goes in and out every half second (live 2026-11-13,
     * 4-2: 37 pairs of lines in 45 s) — the same circle is told again after {@link #TELL_AGAIN_NS} only.
     */
    private String told = "";
    private long toldAt = Long.MIN_VALUE / 2;
    private boolean toldOut = true;
    private String passTold = "";
    /** A portal this close to a station's circle counts as in it (the ship stops by the portal, not on it). */
    static final double PORTAL_MARGIN = 400;
    static final long TELL_AGAIN_NS = 60_000_000_000L;

    Offenders(BotContext ctx) {
        this.ctx = ctx;
    }

    /** When {@link #observe} last looked: a remembered player seen then is in sight now. */
    private long observedAt = Long.MIN_VALUE;
    /**
     * The module's «only the offenders in sight, where they are now» (off by default, as at the behemoth's wait point):
     * a player out of sight leaves no circle where he was seen last.
     */
    private java.util.function.BooleanSupplier inSightOnly = () -> false;

    void setInSightOnly(java.util.function.BooleanSupplier on) {
        inSightOnly = on;
    }

    /** The remembered players whose circles count now: all of {@link #seen}, or those in sight only. */
    private java.util.Collection<Seen> counted() {
        if (!inSightOnly.getAsBoolean()) {
            return seen.values();
        }
        return seen.values().stream().filter(s -> s.nanos() == observedAt).toList();
    }

    private BotConfig.Flee config() {
        return ctx.config().get().flee();
    }

    boolean on() {
        return config().avoid();
    }

    /**
     * Anything to keep clear: remembered players, another company's battle stations. (Stepping away from NPCs that shoot
     * the ship, made 2026-11-13 for Abide I on 2-BL, is gone since 2026-11-16: it broke the Cubikon among its Protegits
     * and the palladium on 5-3.)
     */
    boolean active() {
        return on() || config().stationRadius() > 0;
    }

    /** {@code AssetTypeModule}: a clan battle station. */
    static final int BATTLESTATION = 36;

    /** Another company's clan battle stations on the map (they fire at the ship), when the config keeps away. */
    private volatile List<Circle> stations = List.of();

    private static List<Circle> stations(WorldSnapshot w, int radius) {
        if (radius <= 0) {
            return List.of();
        }
        WorldSnapshot.Hero h = w.hero();
        List<Circle> out = new ArrayList<>();
        for (WorldSnapshot.Asset a : w.assets().values()) {
            // an allied clan's or one with a pact is friendly though of another company (live 2026-11-13 on 3-BL:
            // a player shown friendly in the client, the ship kept off it)
            if (a.type() == BATTLESTATION && a.factionId() != 0 && a.factionId() != h.factionId()
                    && (h.clanId() == 0 || a.clanId() != h.clanId()) && !a.friendlyClan()) {
                String tag = a.clanTag() == null || a.clanTag().isBlank() ? "" : " [" + a.clanTag() + "]";
                out.add(new Circle("station" + tag, a.x(), a.y(), radius));
            }
        }
        return out;
    }

    /** Learns who shoots or killed the ship, and where the remembered ones are; every tick, dead or alive. */
    void observe(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        long now = w.nanos();
        observedAt = now;
        notePlayers(w);
        Set<Integer> group = new java.util.HashSet<>();
        w.group().members().forEach(m -> group.add(m.id()));
        BotConfig.Flee f = config();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.kind() != WorldSnapshot.ShipKind.PLAYER || s.id() == h.id() || group.contains(s.id())
                    || Flee.listed(f.never(), s)) {
                continue;
            }
            if (Flee.shooting(s, h) && remember(s.id(), s.name())) {
                log.warn("Remembered offender {}: shot at a ship", s.name());
            }
        }
        if (w.death() == null) {
            deathTaken = false;
        } else if (!deathTaken) {
            deathTaken = true;
            // killed while getting away: no «got away» after the revive (live 2026-11-12 it said so)
            near = "";
            String killer = w.death().killer();
            // a player's kill: he is (or was) a player ship in sight; NPC kills are not remembered
            WorldSnapshot.Ship k = w.ships().values().stream()
                    .filter(s -> s.kind() == WorldSnapshot.ShipKind.PLAYER && killer != null && killer.equals(s.name()))
                    .findFirst().orElse(null);
            boolean known = killer != null && names.contains(killer.toLowerCase(Locale.ROOT));
            if (k != null && !group.contains(k.id()) && remember(k.id(), k.name())) {
                log.warn("Remembered offender {}: killed a ship", killer);
            } else if (k == null && !known && killer != null && seenPlayer(killer)) {
                names.add(killer.toLowerCase(Locale.ROOT));
                log.warn("Remembered offender {}: killed a ship", killer);
            }
        }
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.kind() == WorldSnapshot.ShipKind.PLAYER && known(s)) {
                ids.add(s.id());
                if (seen.put(s.id(), new Seen(s.name(), s.x(), s.y(), h.mapId(), now)) == null) {
                    sightings++;
                }
            }
        }
        seen.values().removeIf(s -> now - s.nanos() > LAST_SEEN_NS || s.map() != h.mapId());
        java.util.Set<Integer> inSight = new java.util.HashSet<>();
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.kind() == WorldSnapshot.ShipKind.PLAYER && known(s)) {
                inSight.add(s.id());
            }
        }
        ctx.stats().offenders.set(java.util.Set.copyOf(inSight));
        double r = f.avoidRadius();
        stations = stations(w, f.stationRadius());
        // the window shows the players kept off (the config's own option), not the bot's own keeping off NPCs and
        // stations (that is the bot's internal mechanics)
        shown = !f.avoid() ? List.of() : counted().stream().map(s -> new Circle(s.name(), s.x(), s.y(), r)).toList();
    }

    /** The circles kept clear now, any thread. */
    List<Circle> shown() {
        return shown;
    }

    /** The same session goes on after a ship change (logout, the site, login): who attacked is still known. */
    void takeFrom(Offenders previous) {
        ids.addAll(previous.ids);
        names.addAll(previous.names);
        playerNames.putAll(previous.playerNames);
    }

    private final Map<String, Long> playerNames = new HashMap<>();

    /** A name the bot has seen on a player ship (a killer's name may be an NPC's). */
    private boolean seenPlayer(String name) {
        return playerNames.containsKey(name.toLowerCase(Locale.ROOT));
    }

    private void notePlayers(WorldSnapshot w) {
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (s.kind() == WorldSnapshot.ShipKind.PLAYER && s.name() != null) {
                playerNames.put(s.name().toLowerCase(Locale.ROOT), w.nanos());
            }
        }
    }

    private boolean remember(int id, String name) {
        boolean added = ids.add(id);
        if (name != null && !name.isBlank()) {
            added |= names.add(name.toLowerCase(Locale.ROOT));
        }
        return added;
    }

    private boolean known(WorldSnapshot.Ship s) {
        return ids.contains(s.id()) || (s.name() != null && names.contains(s.name().toLowerCase(Locale.ROOT)));
    }

    private int sightings;

    /** Grows each time a remembered player comes into sight: the module's plans near him are to be dropped. */
    int sightings() {
        return sightings;
    }

    /** Remembered players this session. */
    int count() {
        return names.size();
    }

    /** Circles {x, y, r} to keep clear now: remembered players in sight or seen a short while ago. Empty when off. */
    List<double[]> circles() {
        return circles(true);
    }

    /** {@link #circles()}; {@code players} false — the stations' circles only (through the offenders' circles). */
    List<double[]> circles(boolean players) {
        List<double[]> out = new ArrayList<>();
        for (Circle c : stations) {
            out.add(new double[] {c.x(), c.y(), c.radius()});
        }
        if (players && on()) {
            double r = config().avoidRadius();
            for (Seen s : counted()) {
                out.add(new double[] {s.x(), s.y(), r});
            }
        }
        return out;
    }

    /** Whether (x, y) lies in a remembered player's circle that counts now (off — never). */
    boolean inPlayers(double x, double y) {
        if (!on()) {
            return false;
        }
        double r = config().avoidRadius();
        for (Seen s : counted()) {
            if (Math.hypot(s.x() - x, s.y() - y) <= r) {
                return true;
            }
        }
        return false;
    }

    /** The name of the remembered player whose circle the ship is in, or {@code null}. */
    String inside(WorldSnapshot.Hero h) {
        return inside(h, null);
    }

    /**
     * @param through the portal the ship flies to (another map), or {@code null}: a station whose circle holds it is no
     *                bar on the way — its portal is the only way on (live 2026-11-13, 4-2: the portal to 4-4
     *                by a station of another clan, the ship went in and out of its circle until a jump by hand)
     */
    String inside(WorldSnapshot.Hero h, double[] through) {
        return inside(h, through, true);
    }

    /** {@link #inside(WorldSnapshot.Hero, double[])}; {@code players} false — the stations' circles only. */
    String inside(WorldSnapshot.Hero h, double[] through, boolean players) {
        for (Circle c : stations) {
            if (through != null && Math.hypot(c.x() - through[0], c.y() - through[1]) <= c.radius() + PORTAL_MARGIN) {
                if (!c.name().equals(passTold)) {
                    passTold = c.name();
                    log.info("Portal on the way — at {}: passing it by to the portal", c.name());
                }
                continue;
            }
            if (Math.hypot(c.x() - h.x(), c.y() - h.y()) <= c.radius()) {
                return c.name();
            }
        }
        if (!players || !on()) {
            return null;
        }
        double r = config().avoidRadius();
        return counted().stream()
                .filter(s -> Math.hypot(s.x() - h.x(), s.y() - h.y()) <= r)
                .min(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x() - h.x(), s.y() - h.y())))
                .map(Seen::name).orElse(null);
    }

    /**
     * The ship is inside a circle: fly out of it the other way, to the nearest point beyond every circle (so away
     * from the player, not past him). Re-planned every couple of seconds as the player moves.
     *
     * @return the player's name while escaping, {@code null} once out
     */
    String escape(WorldSnapshot w) {
        return escape(w, null);
    }

    /** {@link #escape(WorldSnapshot)} on the way to a portal: see {@link #inside(WorldSnapshot.Hero, double[])}. */
    String escape(WorldSnapshot w, double[] through) {
        return escape(w, through, true, false);
    }

    /**
     * {@link #escape(WorldSnapshot, double[])} with the module's switches: {@code players} false — only the stations'
     * circles are left (through the offenders' circles to a fought target); {@code straight} — out of a player's circle
     * straight away from him, sliding along the map's edge ({@link orbit.bot.mod.BehemothModule#backAway}), as at the
     * behemoth's wait point, instead of the nearest point beyond all circles.
     */
    String escape(WorldSnapshot w, double[] through, boolean players, boolean straight) {
        WorldSnapshot.Hero h = w.hero();
        String who = inside(h, through, players);
        long now = ctx.now();
        if (who == null) {
            if (!near.isEmpty()) {
                if (!toldOut) {
                    log.info("Moved away from {} — working on here", near);
                    toldOut = true;
                }
                near = "";
            }
            return null;
        }
        if (!who.equals(near)) {
            near = who;
            if (!who.equals(told) || now - toldAt >= TELL_AGAIN_NS) {
                log.warn("{} nearby — moving to the other side and working there", who);
                told = who;
                toldAt = now;
                toldOut = false;
            }
            escapePlannedAt = Long.MIN_VALUE / 2;
        }
        if (now - escapePlannedAt >= REPLAN_NS || ctx.nav().idle()) {
            escapePlannedAt = now;
            double[] to = straight ? straightOut(h) : null;
            if (to == null) {
                to = wayOut(w);
            }
            if (to != null) {
                ctx.nav().moveTo(to[0], to[1], false);
            }
        }
        ctx.nav().tick();
        return who;
    }

    /**
     * What a way-out point costs for the NPCs about it, not yet shooting: those that attack on sight much, the others a
     * little (live 2026-11-13 on 2-BL: away from Abide I into Steadfast III and back, to and fro, killed).
     */
    static double crowd(WorldSnapshot w, double x, double y) {
        double cost = 0;
        for (WorldSnapshot.Ship s : w.ships().values()) {
            if (!s.npc()) {
                continue;
            }
            double d = Math.hypot(s.x() - x, s.y() - y);
            if (d < CROWD_REACH) {
                cost += (CROWD_REACH - d) * (orbit.bot.mod.Threats.aggressive(s.name()) ? 4 : 1);
            }
        }
        return cost;
    }

    /** NPCs this close to a way-out point weigh on it. */
    static final double CROWD_REACH = 1_200;

    /** A way-out point in the config's avoided part costs this much: any allowed one is taken first. */
    static final double AVOIDED_COST = 5e5;
    /** Each unit of distance from the preferred part adds this much: the way out leans toward the work. */
    static final double PREFERRED_PULL = 0.5;

    /** The centres of a zone grid's marked cells, in map coordinates. */
    static List<double[]> cells(BotConfig.ZoneGrid g, MapCatalog.MapInfo map) {
        List<double[]> out = new java.util.ArrayList<>();
        if (g == null || g.isEmpty()) {
            return out;
        }
        double cw = map.width() / (double) g.resolution();
        double ch = map.height() / (double) g.resolution();
        for (int r = 0; r < g.rows().size(); r++) {
            String row = g.rows().get(r);
            for (int c = 0; c < row.length(); c++) {
                if (row.charAt(c) == '#') {
                    out.add(new double[] {(c + 0.5) * cw, (r + 0.5) * ch});
                }
            }
        }
        return out;
    }

    /** The distance from (x, y) to the nearest of {@code points}; 0 for none. */
    static double nearest(List<double[]> points, double x, double y) {
        double best = Double.MAX_VALUE;
        for (double[] p : points) {
            best = Math.min(best, Math.hypot(p[0] - x, p[1] - y));
        }
        return points.isEmpty() ? 0 : best;
    }

    /** The side {@link #straightOut} turned to last (+1 / −1, 0 straight), tried first again. */
    private int straightSide;

    /**
     * Straight away from the nearest remembered player whose circle holds the ship, {@link #OUT} past its edge, turned
     * along the map's edge when that way runs into it; {@code null} when the ship is in a station's circle only.
     */
    private double[] straightOut(WorldSnapshot.Hero h) {
        double r = config().avoidRadius();
        Seen nearest = null;
        double nd = Double.MAX_VALUE;
        List<double[]> centres = new ArrayList<>();
        for (Seen s : counted()) {
            centres.add(new double[] {s.x(), s.y()});
            double d = Math.hypot(s.x() - h.x(), s.y() - h.y());
            if (d <= r && d < nd) {
                nd = d;
                nearest = s;
            }
        }
        if (nearest == null) {
            return null;
        }
        MapCatalog.MapInfo map = ctx.maps().info(h.mapId());
        int width = map.width() > 0 ? map.width() : 21_000;
        int height = map.height() > 0 ? map.height() : 13_100;
        int[] p = orbit.bot.mod.BehemothModule.backAway(h.x(), h.y(), nearest.x(), nearest.y(), r + OUT, centres, r,
                width, height, straightSide);
        straightSide = p[2];
        return new double[] {p[0], p[1]};
    }

    /** The nearest point on the map beyond all circles: 32 directions round each circle the ship is in. */
    private double[] wayOut(WorldSnapshot w) {
        WorldSnapshot.Hero h = w.hero();
        MapCatalog.MapInfo map = ctx.maps().info(h.mapId());
        double margin = 300;
        List<double[]> circles = circles();
        // the config's zones of the map (2026-11-16, GE1 on 5-3: fled from Interceptors into the avoided part,
        // out of the palladium field, and could not come back): never into the avoided part when there is another
        // way, and rather toward the preferred one
        BotConfig.Zones zones = ctx.config().get().zones().get(h.mapId());
        BotConfig.ZoneGrid avoided = zones == null || zones.avoided() == null || zones.avoided().isEmpty() ? null : zones.avoided();
        List<double[]> preferred = zones == null || zones.preferred() == null ? List.of() : cells(zones.preferred(), map);
        double[] best = null;
        double bestCost = Double.MAX_VALUE;
        for (double[] c : circles) {
            if (Math.hypot(c[0] - h.x(), c[1] - h.y()) > c[2]) {
                continue;
            }
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16;
                double x = c[0] + Math.cos(a) * (c[2] + OUT);
                double y = c[1] + Math.sin(a) * (c[2] + OUT);
                if (x < margin || y < margin || x > map.width() - margin || y > map.height() - margin) {
                    continue;
                }
                boolean clear = circles.stream().noneMatch(o -> Math.hypot(o[0] - x, o[1] - y) <= o[2]);
                // away from the player: the flight there must not pass closer to him than the ship is now
                double toward = orbit.bot.nav.Navigator.distanceToSegment(c[0], c[1], h.x(), h.y(), x, y);
                double now = Math.hypot(c[0] - h.x(), c[1] - h.y());
                double cost = Math.hypot(x - h.x(), y - h.y()) + (clear ? 0 : 1e6) + (toward < now - 1 ? 1e5 : 0)
                        + crowd(w, x, y)
                        + (avoided != null && avoided.contains(x, y, map.width(), map.height()) ? AVOIDED_COST : 0)
                        + PREFERRED_PULL * nearest(preferred, x, y);
                if (cost < bestCost) {
                    bestCost = cost;
                    best = new double[] {x, y};
                }
            }
        }
        if (best == null) {
            // in a corner with no room: straight away from the nearest one, as far as the map lets
            double[] c = circles.stream().min(java.util.Comparator.comparingDouble(o -> Math.hypot(o[0] - h.x(), o[1] - h.y())))
                    .orElse(null);
            if (c == null) {
                return null;
            }
            double d = Math.max(1, Math.hypot(h.x() - c[0], h.y() - c[1]));
            double x = Math.max(margin, Math.min(map.width() - margin, c[0] + (h.x() - c[0]) / d * (c[2] + OUT)));
            double y = Math.max(margin, Math.min(map.height() - margin, c[1] + (h.y() - c[1]) / d * (c[2] + OUT)));
            best = new double[] {x, y};
        }
        return best;
    }
}
