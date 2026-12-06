package orbit.bot.run;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import orbit.config.BotConfig;
import orbit.world.Quests;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Galaxy Trek's daily missions beside any module (docs/GALAXY-TREK.md): the day's list asked again after a mission is
 * turned in and after the server's day reset (the login asks it once), mines laid for a «fire mines» mission, the
 * retriever that spends Permits (Permit+) sent through the dispatch for a «spend Permit» mission, the progress told in
 * the journal. What the module does anyway counts by itself (travel, NPC damage, rockets and lasers fired, the cargo boxes
 * with the quests alongside on). The FTL keys are spent on searches as the window's «Explore» does (the largest batch of
 * 10, 5 or 1 the keys pay for). Not here: passing a galaxy gate, the GGEU dispatch gates, damage on special maps.
 *
 * <p>Settings {@code modules.quests}: {@code trekDailies} (off), {@code trekMine} (the mine,
 * {@code ammunition_mine_acm-01}), {@code trekPermitRetriever} («R-03»), {@code trekPermitPlusRetriever} («R-06»),
 * {@code trekSearch} (on: spend the keys on searches).
 */
public final class TrekCare {

    private static final Logger log = LoggerFactory.getLogger(TrekCare.class);

    /** The server's day reset (UTC): yesterday's missions cancelled, the new list ready a little after. */
    static final int RESET_HOUR = 4;
    static final int RESET_MINUTE = 40;
    /** The list is asked no more often than this. */
    static final long LIST_GAP_MS = 60_000;
    /** With no mission seen, the list asked again after this. */
    static final long EMPTY_RETRY_MS = 20 * 60_000L;
    /** Between two mines; a mine that did not count twice in a row ends the mines on that map. */
    static final long MINE_GAP_MS = 30_000;
    static final long MINE_CHECK_MS = 8_000;
    /** A retriever for a permit mission asked again no sooner than this. */
    static final long PERMIT_GAP_MS = 5 * 60_000L;
    /** The progress told again no more often than this (a mission turned in is told at once). */
    static final long TELL_GAP_MS = 15 * 60_000L;

    static final String PERMIT = "resource_collectable_permit";
    static final String PERMIT_PLUS = "resource_collectable_permit-plus";
    /** The «fire ammunition» condition's first match for mines (1 lasers, 2 rockets, as the client's damage kinds). */
    static final int KIND_MINES = 3;

    private final BotContext ctx;
    private final DispatchCare dispatch;
    private long listAt = Long.MIN_VALUE / 2;
    private long listDue = Long.MIN_VALUE / 2;
    private String resetDay = "";
    private Set<Integer> seen = Set.of();
    private long mineAt = Long.MIN_VALUE / 2;
    private double mineCountBefore = -1;
    private int minesUncounted;
    private final Set<Integer> mineMapsOff = new HashSet<>();
    private long permitAt = Long.MIN_VALUE / 2;
    private long toldAt = Long.MIN_VALUE / 2;
    private String told = "";
    private boolean noMineTold;
    private long searchAt = Long.MIN_VALUE / 2;
    private double keysSeen = -1;
    private long stateDue = Long.MIN_VALUE / 2;
    private double keysAtSearch = -1;
    private long searchPausedUntil = Long.MIN_VALUE / 2;
    /** A search the keys did not answer within this: no searches for {@link #SEARCH_PAUSE_MS}. */
    static final long SEARCH_ANSWER_MS = 20_000;
    static final long SEARCH_PAUSE_MS = 10 * 60_000L;
    /** Between two searches (each answered by the keys' update and the result). */
    static final long SEARCH_GAP_MS = 6_000;
    /** The batches the window offers, largest first. */
    static final int[] BATCHES = {10, 5, 1};

    public TrekCare(BotContext ctx, DispatchCare dispatch) {
        this.ctx = ctx;
        this.dispatch = dispatch;
    }

    static boolean on(BotConfig c) {
        JsonNode s = c.modules().get(BotConfig.Module.QUESTS.key());
        return s != null && s.path("trekDailies").asBoolean(false);
    }

    /** The open Galaxy Trek missions of the day. */
    static List<Quests.Quest> missions(WorldSnapshot w) {
        List<Quests.Quest> out = new ArrayList<>();
        for (Quests.Quest q : w.quests().active().values()) {
            if (Quests.TREK.equals(q.source())) {
                out.add(q);
            }
        }
        return out;
    }

    /** The first open leaf of the missions with this condition type whose first match passes, {@code null} none. */
    static Quests.Condition open(List<Quests.Quest> missions, int type, java.util.function.Predicate<Quests.Condition> which) {
        for (Quests.Quest q : missions) {
            for (Quests.Condition c : q.leaves()) {
                if (c.type() == type && !c.completed() && c.current() < c.target() && which.test(c)) {
                    return c;
                }
            }
        }
        return null;
    }

    public void tick(boolean busy) {
        BotConfig c = ctx.config().get();
        if (!on(c)) {
            return;
        }
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0 || w.death() != null) {
            return;
        }
        long now = ctx.now();
        JsonNode s = c.modules().get(BotConfig.Module.QUESTS.key());
        List<Quests.Quest> missions = missions(w);
        list(missions, now);
        search(s, w, now);
        if (missions.isEmpty()) {
            return;
        }
        tell(missions, now);
        boolean instanced = orbit.config.GateCatalog.instanced(h.mapId());
        if (!instanced) {
            permits(s, w, missions, now);
            if (!busy) {
                mines(s, w, missions, now);
            }
        }
    }

    /** The list asked after the day reset, after a mission left it (turned in), and again while none is seen. */
    private void list(List<Quests.Quest> missions, long now) {
        Set<Integer> ids = new HashSet<>();
        missions.forEach(q -> ids.add(q.id()));
        if (!seen.isEmpty() && !ids.containsAll(seen)) {
            listDue = now + ctx.react(3_000, 8_000); // one turned in: the server may hand the next ones
        }
        seen = ids;
        ZonedDateTime utc = ZonedDateTime.now(ZoneOffset.UTC);
        String day = utc.toLocalDate().toString();
        boolean afterReset = utc.getHour() > RESET_HOUR || utc.getHour() == RESET_HOUR && utc.getMinute() >= RESET_MINUTE;
        if (afterReset && !day.equals(resetDay)) {
            if (!resetDay.isEmpty()) {
                listDue = now + ctx.react(5_000, 60_000);
            }
            resetDay = day;
        }
        if (missions.isEmpty() && ms(now - listAt) > EMPTY_RETRY_MS) {
            listDue = now;
        }
        if (now >= listDue && ms(now - listAt) > LIST_GAP_MS && listDue > listAt) {
            listAt = now;
            ctx.actions().trekMissionList();
        }
    }

    /**
     * The FTL keys spent on searches: the largest batch the keys pay for ({@code cost × count ≤ keys}, as the window
     * checks), one request at a time; after the keys change the event's state is asked again, as the client does.
     */
    private void search(JsonNode s, WorldSnapshot w, long now) {
        Quests.Passes p = w.quests().passes();
        double keys = p.trekKeys();
        if (keysSeen >= 0 && keys != keysSeen) {
            stateDue = now + ctx.react(300, 1_200);
        }
        keysSeen = keys;
        if (stateDue > 0 && now >= stateDue) {
            stateDue = Long.MIN_VALUE / 2;
            ctx.actions().trekState();
            return;
        }
        if (keysAtSearch >= 0) {
            if (keys != keysAtSearch) {
                keysAtSearch = -1; // answered
            } else if (ms(now - searchAt) > SEARCH_ANSWER_MS) {
                keysAtSearch = -1;
                searchPausedUntil = now + SEARCH_PAUSE_MS * 1_000_000;
                log.info("Galaxy Trek: the search was not answered (keys still {}) — no searches for 10 min", fmt(keys));
            }
        }
        if (!s.path("trekSearch").asBoolean(true) || keys < 0 || p.trekCost() <= 0 || ms(now - searchAt) < SEARCH_GAP_MS
                || keysAtSearch >= 0 || now < searchPausedUntil) {
            return;
        }
        int n = batch(keys, p.trekCost());
        if (n > 0) {
            searchAt = now + ctx.react(0, 3_000);
            keysAtSearch = keys;
            log.info("Galaxy Trek: searching ×{} ({} keys of {}, {} per search)", n, fmt(p.trekCost() * n), fmt(keys),
                    fmt(p.trekCost()));
            ctx.actions().trekSearch(n);
        }
    }

    /** The largest batch of {@link #BATCHES} the keys pay for, {@code 0} none (or the cost not known). */
    static int batch(double keys, double cost) {
        if (keys < 0 || cost <= 0) {
            return 0;
        }
        for (int n : BATCHES) {
            if (cost * n <= keys) {
                return n;
            }
        }
        return 0;
    }

    /** «Spend Permit / Permit+»: the retriever that costs one sent through the dispatch until the mission is done. */
    private void permits(JsonNode s, WorldSnapshot w, List<Quests.Quest> missions, long now) {
        if (ms(now - permitAt) < PERMIT_GAP_MS || dispatch.wanting()) {
            return;
        }
        Quests.Condition plus = open(missions, Quests.SPEND_ITEM, x -> x.matches().contains(PERMIT_PLUS));
        Quests.Condition permit = open(missions, Quests.SPEND_ITEM,
                x -> x.matches().contains(PERMIT) && !x.matches().contains(PERMIT_PLUS));
        if (permit != null) {
            permitAt = now;
            dispatch.want(s.path("trekPermitRetriever").asText("R-03"),
                    "Galaxy Trek «spend Permit» " + (int) permit.current() + "/" + (int) permit.target());
        } else if (plus != null) {
            permitAt = now;
            dispatch.want(s.path("trekPermitPlusRetriever").asText("R-06"),
                    "Galaxy Trek «spend Permit+» " + (int) plus.current() + "/" + (int) plus.target());
        }
    }

    /**
     * «Fire mines»: one mine every {@link #MINE_GAP_MS} on an ordinary map, the counter checked after each — a map where
     * two mines in a row did not count gets no more (some maps do not count them at all).
     */
    private void mines(JsonNode s, WorldSnapshot w, List<Quests.Quest> missions, long now) {
        Quests.Condition m = open(missions, Quests.SPEND_AMMUNITION, x -> x.match(0) == KIND_MINES);
        if (m == null) {
            mineCountBefore = -1;
            return;
        }
        int map = w.hero().mapId();
        if (mineCountBefore >= 0 && ms(now - mineAt) > MINE_CHECK_MS) {
            if (m.current() > mineCountBefore) {
                minesUncounted = 0;
            } else if (++minesUncounted >= 2) {
                mineMapsOff.add(map);
                minesUncounted = 0;
                log.info("Galaxy Trek: mines do not count on {} — none laid there any more",
                        ctx.maps().info(map).name());
            }
            mineCountBefore = -1;
        }
        if (mineMapsOff.contains(map) || ms(now - mineAt) < MINE_GAP_MS) {
            return;
        }
        String id = s.path("trekMine").asText("ammunition_mine_acm-01");
        WorldSnapshot.Item it = w.items().get(id);
        if (it == null || it.counter() <= 0) {
            if (!noMineTold) {
                noMineTold = true;
                log.info("Galaxy Trek: no {} for the «fire mines» mission", orbit.config.ItemCatalog.label(id));
            }
            return;
        }
        if (it.timerState() == orbit.protocol.gen.TimerStateModule.TIMERSTATE_ACTIVE
                || it.timerState() == orbit.protocol.gen.TimerStateModule.TIMERSTATE_COOLING_DOWN) {
            return;
        }
        noMineTold = false;
        mineAt = now + ctx.react(0, 4_000);
        mineCountBefore = m.current();
        ctx.actions().useItem(id);
    }

    /** The day's missions in one line when they change (a mission turned in at once, the progress at most every 15 min). */
    private void tell(List<Quests.Quest> missions, long now) {
        StringBuilder line = new StringBuilder();
        int open = 0;
        for (Quests.Quest q : missions) {
            for (Quests.Condition c : q.leaves()) {
                if (c.completed() || c.current() >= c.target()) {
                    continue;
                }
                open++;
                if (!line.isEmpty()) {
                    line.append("; ");
                }
                line.append(q.id()).append(' ').append(fmt(c.current())).append('/').append(fmt(c.target()));
            }
        }
        String state = missions.size() + " missions, open " + open + (line.isEmpty() ? "" : ": " + line);
        if (state.equals(told)) {
            return;
        }
        boolean countChanged = told.isEmpty() || !told.startsWith(missions.size() + " missions, open " + open);
        if (!countChanged && ms(now - toldAt) < TELL_GAP_MS) {
            return;
        }
        told = state;
        toldAt = now;
        log.info("Galaxy Trek: {}", state);
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000;
    }
}
