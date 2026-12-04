package orbit.bot.run;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import orbit.world.QuestTexts;
import orbit.world.Quests;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One visit to the quest giver of the own home base, as recorded with the client (ru1 2026-11-12, plan 5b.9):
 * to the nearest own map with a quest giver (x-1, x-4, x-5, x-8) and to within reach of the giver (a map asset of type 34; the server switches it on at
 * about 400 and sends its quest list itself), a click on it ({@code MapAssetActivationRequest}), the window
 * ({@code QuestGiverApproachedRequest}, {@code QuestSettingsRequest}), the conditions of each offered quest of a wanted
 * type ({@code QuestInfoRequest}), Accept for those the bot can do ({@code QuestAcceptRequest}, one by one, while
 * there are slots), and the window closed ({@code QuestGiverWindowClosedRequest}). Pauses as in the recording.
 */
public final class QuestGiverVisit {

    /**
     * Offers already logged as «cannot do», by account and quest ({@code account/questId}, one a line): said once per
     * account for good — kept in {@link #SKIPPED_FILE} across restarts. A quest that becomes doable is logged as taken.
     */
    private static final java.util.Set<String> SKIPPED_TOLD = java.util.concurrent.ConcurrentHashMap.newKeySet();
    static final java.nio.file.Path SKIPPED_FILE = java.nio.file.Path.of("local", "quests-skipped-told.txt");
    private static volatile boolean skippedLoaded;

    /** True the first time this account's offer is told as «cannot do» (then remembered in the file). */
    static boolean firstSkip(String key) {
        if (!skippedLoaded) {
            synchronized (SKIPPED_TOLD) {
                if (!skippedLoaded) {
                    try {
                        if (java.nio.file.Files.exists(SKIPPED_FILE)) {
                            java.nio.file.Files.readAllLines(SKIPPED_FILE).stream().map(String::strip)
                                    .filter(l -> !l.isEmpty()).forEach(SKIPPED_TOLD::add);
                        }
                    } catch (java.io.IOException ignored) {
                        // only fewer lines saved from the log
                    }
                    skippedLoaded = true;
                }
            }
        }
        if (!SKIPPED_TOLD.add(key)) {
            return false;
        }
        try {
            java.nio.file.Files.createDirectories(SKIPPED_FILE.getParent());
            java.nio.file.Files.writeString(SKIPPED_FILE, key + "\n", java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND);
        } catch (java.io.IOException ignored) {
            // told again after a restart, no harm
        }
        return true;
    }

    private static final Logger log = LoggerFactory.getLogger(QuestGiverVisit.class);

    static final int GIVER_TYPE = 34;
    /** The server switched the giver on at 397 and off at 427 (recording): stop this close. */
    static final double NEAR = 250;
    /** No answer from the server this long: the step is given up. */
    static final long ANSWER_MS = 8_000;
    /** Offers asked about a second time in this visit. */
    private final java.util.Set<Integer> askedAgain = new java.util.HashSet<>();
    /** Waited at the giver this long for the server to switch it on: closer, then give up. */
    static final long SWITCH_ON_MS = 20_000;
    /** Taken away from the giver this long (the ship kept off a player…) and not back: the visit is given up. */
    static final long BACK_MS = 120_000;

    enum Step { TO_BASE, FIND, TO_GIVER, WAIT_ON, CLICKED, OPENED, READING, ACCEPTING, CLOSING, DONE, FAILED }

    private final BotContext ctx;
    private final Set<Integer> types;
    private final Predicate<Quests.Quest> doable;
    /** Quests marked First: read and taken whatever their type. */
    private final Set<Integer> always;
    /** Maps where a quest giver was seen ({@link orbit.world.maps.GiverMaps}). */
    private Set<Integer> givers = Set.of();

    /** The maps the bot saw a quest giver on, tried too. */
    /** Offers never read nor taken (the quests failed this session), the rest as before. */
    private Predicate<Integer> refused = id -> false;

    public QuestGiverVisit withRefused(Predicate<Integer> refused) {
        this.refused = refused;
        return this;
    }

    public QuestGiverVisit withGiverMaps(Set<Integer> maps) {
        givers = Set.copyOf(maps);
        return this;
    }

    /** Another company's map: N-x with N its number. */
    private static boolean enemy(String name, int faction) {
        if (name.length() < 2 || name.charAt(1) != '-') {
            return false;
        }
        int company = name.charAt(0) - '0';
        return company >= 1 && company <= 3 && company != faction;
    }
    private Step step = Step.TO_BASE;
    private final List<Integer> bases = new ArrayList<>();
    private int base;
    private int giver;
    private long at;
    private boolean started;
    private final Deque<Integer> toRead = new ArrayDeque<>();
    private int reading;
    private final Deque<Integer> toTake = new ArrayDeque<>();
    private int taking;
    /** Since when the ship flies back to the giver before taking (0: by it). */
    private long backSince;
    private int missionSlots;
    private int eventSlots;
    private final List<Integer> taken = new ArrayList<>();
    private String why = "";

    /**
     * @param types  quest types to take ({@link Quests#MISSION}, {@link Quests#DAILY}…)
     * @param doable whether the bot can do a quest (by its conditions)
     */
    public QuestGiverVisit(BotContext ctx, Set<Integer> types, Predicate<Quests.Quest> doable) {
        this(ctx, types, doable, Set.of());
    }

    public QuestGiverVisit(BotContext ctx, Set<Integer> types, Predicate<Quests.Quest> doable, Set<Integer> always) {
        this.ctx = ctx;
        this.types = Set.copyOf(types);
        this.doable = doable;
        this.always = Set.copyOf(always);
    }

    public Step step() {
        return step;
    }

    public boolean done() {
        return step == Step.DONE || step == Step.FAILED;
    }

    public boolean failed() {
        return step == Step.FAILED;
    }

    /** Quests taken on this visit. */
    public List<Integer> taken() {
        return List.copyOf(taken);
    }

    public String status() {
        return switch (step) {
            case TO_BASE -> "Quests: flying to the quest giver on " + ctx.maps().info(base).name();
            case FIND, TO_GIVER, WAIT_ON -> "Quests: to the quest giver";
            case CLICKED, OPENED, READING, ACCEPTING, CLOSING -> "Quests: at the quest giver";
            case DONE -> "Quests: taken " + taken.size();
            case FAILED -> "Quests: " + why;
        };
    }

    /** @return true while the visit steers the ship */
    public boolean tick() {
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        long now = ctx.now();
        if (!started) {
            started = true;
            bases.addAll(bases(h));
            if (bases.isEmpty()) {
                return fail("no route to the home base");
            }
            base = bases.removeFirst();
            ctx.traveler().travel(base, Double.NaN, Double.NaN);
        }
        return switch (step) {
            case TO_BASE -> toBase(w, now);
            case FIND -> find(w, now);
            case TO_GIVER -> toGiver(w, now);
            case WAIT_ON -> waitOn(w, now);
            case CLICKED -> clicked(now);
            case OPENED -> opened(w, now);
            case READING -> reading(w, now);
            case ACCEPTING -> accepting(w, now);
            case CLOSING -> closing(now);
            case DONE, FAILED -> false;
        };
    }

    private boolean toBase(WorldSnapshot w, long now) {
        if (w.hero().mapId() != base) {
            if (ctx.traveler().state() == orbit.bot.nav.Traveler.State.FAILED) {
                return fail("no route to " + ctx.maps().info(base).name());
            }
            ctx.ship().want(ctx.config().get().general().travel());
            ctx.traveler().tick();
            return true;
        }
        step = Step.FIND;
        at = now;
        return true;
    }

    private boolean find(WorldSnapshot w, long now) {
        WorldSnapshot.Asset g = w.assets().values().stream().filter(a -> a.type() == GIVER_TYPE).findFirst().orElse(null);
        if (g != null) {
            giver = g.id();
            log.info("Quest giver {} on {} — flying to it", g.name(), ctx.maps().info(base).name());
            double a = ctx.random().nextDouble() * 2 * Math.PI;
            double r = 80 + ctx.random().nextDouble() * (NEAR - 100);
            ctx.nav().moveTo(g.x() + Math.cos(a) * r, g.y() + Math.sin(a) * r, false);
            step = Step.TO_GIVER;
            at = now;
            return true;
        }
        if (now - at > ANSWER_MS * 1_000_000) {
            if (!bases.isEmpty()) {
                base = bases.removeFirst();
                log.info("On {} no quest giver — flying to {}", ctx.maps().info(w.hero().mapId()).name(),
                        ctx.maps().info(base).name());
                ctx.traveler().travel(base, Double.NaN, Double.NaN);
                step = Step.TO_BASE;
                return true;
            }
            return fail("quest giver not found");
        }
        return true;
    }

    private boolean toGiver(WorldSnapshot w, long now) {
        WorldSnapshot.Asset g = w.assets().get(giver);
        if (g == null) {
            step = Step.FIND;
            at = now;
            return true;
        }
        if (w.quests().givers().contains(giver) && !w.hero().moving()) {
            step = Step.WAIT_ON;
            at = now;
            return true;
        }
        if (ctx.nav().idle()) {
            step = Step.WAIT_ON;
            at = now;
            return true;
        }
        ctx.nav().tick();
        return true;
    }

    private boolean waitOn(WorldSnapshot w, long now) {
        if (w.quests().givers().contains(giver)) {
            // in the recording the click came 0.2 s to 45 s after it switched on; a short look before the click
            if (at > 0) {
                at = -(now + ctx.pause(700, 1_800)); // negative: the click's time
                return true;
            }
            if (now >= -at) {
                ctx.actions().activateAsset(giver);
                step = Step.CLICKED;
                at = now + ctx.pause(400, 650);
            }
            return true;
        }
        if (at < 0) {
            at = now; // switched off again before the click
        }
        if (now - at > SWITCH_ON_MS * 1_000_000) {
            return fail("the quest giver did not switch on");
        }
        if (now - at > SWITCH_ON_MS / 2 * 1_000_000 && ctx.nav().idle()) {
            WorldSnapshot.Asset g = w.assets().get(giver);
            if (g != null) {
                ctx.nav().moveTo(g.x() + 60, g.y() + 40, false); // closer
            }
        }
        ctx.nav().tick();
        return true;
    }

    private boolean clicked(long now) {
        if (now < at) {
            return true;
        }
        ctx.actions().questGiverApproached(giver);
        ctx.actions().questSettings();
        step = Step.OPENED;
        at = now + ctx.pause(1_000, 2_000);
        return true;
    }

    private boolean opened(WorldSnapshot w, long now) {
        if (now < at) {
            return true;
        }
        Quests q = w.quests();
        missionSlots = q.maxQuests();
        eventSlots = q.maxEventQuests();
        int level = w.hero().level();
        // «highLevelFirst» (the leveling quests configs, a user's choice 2026-11-25): the offers of the highest level the
        // pilot may take first — read and taken before the lower ones while the mission slots last
        java.util.List<Quests.Offer> offers = new java.util.ArrayList<>(q.offers());
        com.fasterxml.jackson.databind.JsonNode qs = ctx.config().get().modules().get("quests");
        if (qs != null && qs.path("highLevelFirst").asBoolean(false)) {
            offers.sort(java.util.Comparator.comparingInt(Quests.Offer::minLevel).reversed());
        }
        for (Quests.Offer o : offers) {
            if (o.status() == Quests.ACCEPTABLE && (always.contains(o.questId()) || types.stream().anyMatch(o::is))
                    && (level <= 0 || o.minLevel() <= level) && slotFor(o) && !refused.test(o.questId())) {
                if (always.contains(o.questId())) {
                    toRead.addFirst(o.questId()); // marked First: read and taken before the rest
                } else {
                    toRead.add(o.questId());
                }
            }
        }
        log.info("Quest giver: quests {}, matching by type {} (mission slots {}, for events {})", q.offers().size(),
                toRead.size(), missionSlots, eventSlots);
        step = Step.READING;
        at = now;
        return true;
    }

    private boolean slotFor(Quests.Offer o) {
        if (o.is(Quests.MISSION) || o.is(Quests.CHALLENGE)) {
            return missionSlots > 0;
        }
        if (o.is(Quests.EVENT)) {
            return eventSlots > 0;
        }
        return true; // daily and weekly were taken with no mission slot left (recording)
    }

    /** The server's own fields of a quest's conditions (type: matches), to learn what an unknown one asks for. */
    static String raw(Quests.Quest q) {
        List<String> parts = new ArrayList<>();
        for (Quests.Condition c : q.leaves()) {
            parts.add(c.type() + ":" + c.matches());
        }
        return " (server conditions " + String.join("; ", parts) + ")";
    }

    private boolean reading(WorldSnapshot w, long now) {
        if (reading != 0) {
            Quests.Quest d = w.quests().details().get(reading);
            if (d == null) {
                if (now - at > ANSWER_MS * 1_000_000) {
                    // asked once more at the end (live 2026-11-25 on int1: no answer for 20003 while the server moved the
                    // ship twice; it had answered for the same quest before)
                    if (askedAgain.add(reading)) {
                        log.info("Quest {}: the server sent no conditions — will ask again", reading);
                        toRead.addLast(reading);
                    } else {
                        log.warn("Quest {}: the server sent no conditions", reading);
                    }
                    reading = 0;
                    at = now + ctx.pause(1_000, 3_000);
                }
                return true;
            }
            boolean can = doable.test(d);
            // «cannot do» once per quest and account (kept across restarts): every visit lists the same offers again
            String account = org.slf4j.MDC.get("account");
            if (can || firstSkip((account == null ? "" : account) + "/" + d.id())) {
                log.info("Quest {} ({}): {} — {}{}", orbit.world.QuestTitles.label(d.id()), QuestTexts.type(d.types()),
                        describe(d), can ? "fits, queued" : "not supported, skipping", can ? "" : raw(d));
            }
            if (can) {
                toTake.add(d.id());
            }
            reading = 0;
            at = now + ctx.pause(1_000, 3_500);
            return true;
        }
        if (now < at) {
            return true;
        }
        if (!toRead.isEmpty()) {
            reading = toRead.removeFirst();
            ctx.actions().questInfo(reading);
            at = now;
            return true;
        }
        bestRewardsFirst(w);
        step = Step.ACCEPTING;
        at = now + ctx.pause(1_500, 4_000);
        return true;
    }

    /**
     * «bestRewardsFirst» (the leveling quests configs, user's rule 2026-12-01): of the quests read, the best rewards are taken
     * first while the slots last — experience, then uridium; the quests marked First stay ahead.
     */
    private void bestRewardsFirst(WorldSnapshot w) {
        com.fasterxml.jackson.databind.JsonNode qs = ctx.config().get().modules().get("quests");
        if (qs == null || !qs.path("bestRewardsFirst").asBoolean(false) || toTake.size() < 2) {
            return;
        }
        List<Integer> sorted = new ArrayList<>(toTake);
        sorted.sort(java.util.Comparator.<Integer>comparingInt(id -> always.contains(id) ? 0 : 1)
                .thenComparing(java.util.Comparator.<Integer>comparingLong(id -> reward(w, id, "currency_experience")).reversed())
                .thenComparing(java.util.Comparator.<Integer>comparingLong(id -> reward(w, id, "currency_uridium")).reversed()));
        if (!sorted.equals(new ArrayList<>(toTake))) {
            log.info("Quests: taking the best reward first — {}", sorted.stream().map(id -> id + " ("
                    + orbit.world.Num.group(reward(w, id, "currency_experience")) + " experience)").toList());
        }
        toTake.clear();
        toTake.addAll(sorted);
    }

    private static long reward(WorldSnapshot w, int quest, String lootId) {
        Quests.Quest d = w.quests().details().get(quest);
        return d == null ? 0 : d.rewards().stream().filter(r -> lootId.equals(r.lootId())).mapToLong(Quests.Reward::amount).sum();
    }

    /**
     * Out of the giver's reach: the server switched it off or the ship is farther than it switches on. The quests are read
     * from afar, but taken only by it (live 2026-12-02 on int2: the window opened, then a player came by, the ship kept
     * off him and every quest after it went unanswered).
     */
    private boolean away(WorldSnapshot w) {
        WorldSnapshot.Asset g = w.assets().get(giver);
        return g == null || !w.quests().givers().contains(giver)
                || Math.hypot(g.x() - w.hero().x(), g.y() - w.hero().y()) > SWITCHES_ON;
    }

    /** The server switched the giver on at 397 (recording). */
    static final double SWITCHES_ON = 400;

    /**
     * Back to the giver before the next quest is taken; once by it again, it is clicked as at first.
     *
     * @return true while on the way back
     */
    private boolean back(WorldSnapshot w, long now) {
        if (backSince == 0) {
            if (!away(w)) {
                return false;
            }
            WorldSnapshot.Asset g = w.assets().get(giver);
            if (g == null) {
                fail("the quest giver is out of sight");
                return true;
            }
            log.info("Quest giver: the ship drifted away from it — returning, then taking quests");
            backSince = now;
            ctx.nav().moveTo(g.x() + 60, g.y() + 40, false);
            return true;
        }
        if (away(w) || w.hero().moving()) {
            if (now - backSince > BACK_MS * 1_000_000) {
                fail("cannot get back to the quest giver");
                return true;
            }
            WorldSnapshot.Asset g = w.assets().get(giver);
            if (g != null && ctx.nav().idle() && away(w)) {
                ctx.nav().moveTo(g.x() + 60, g.y() + 40, false);
            }
            ctx.nav().tick();
            return true;
        }
        backSince = 0;
        ctx.actions().activateAsset(giver);
        ctx.actions().questGiverApproached(giver);
        at = now + ctx.pause(1_000, 2_000);
        return true;
    }

    private boolean accepting(WorldSnapshot w, long now) {
        Quests q = w.quests();
        if (taking != 0) {
            if (q.active().containsKey(taking)) {
                taken.add(taking);
                Quests.Offer o = q.offers().stream().filter(x -> x.questId() == taking).findFirst().orElse(null);
                if (o != null && (o.is(Quests.MISSION) || o.is(Quests.CHALLENGE) || o.is(Quests.STARTER))) {
                    // a starter quest takes a mission slot too (live 2026-11-26 on int1: after 20009 the server left four
                    // missions unanswered); only the leveling configs take starter quests
                    missionSlots--;
                } else if (o != null && o.is(Quests.EVENT)) {
                    eventSlots--;
                }
                taking = 0;
                at = now + ctx.pause(1_800, 3_000);
            } else if (now - at > ANSWER_MS * 1_000_000) {
                if (away(w)) {
                    toTake.addFirst(taking); // asked from afar: asked again by the giver
                } else {
                    log.warn("Quest {} not taken: server did not answer", taking);
                }
                taking = 0;
            }
            return true;
        }
        if (step == Step.ACCEPTING && !toTake.isEmpty() && back(w, now)) {
            return step != Step.FAILED;
        }
        if (now < at) {
            return true;
        }
        while (!toTake.isEmpty()) {
            int id = toTake.removeFirst();
            Quests.Offer o = q.offers().stream().filter(x -> x.questId() == id).findFirst().orElse(null);
            if (o == null || o.status() != Quests.ACCEPTABLE || !slotFor(o)) {
                // live 2026-11-12 on ru1: after three daily quests two more were left without a word
                log.info("Quest {} not taking: {}", id, o == null ? "no longer in the list"
                        : o.status() != Quests.ACCEPTABLE ? "the server no longer allows taking (" + status(o.status()) + ")"
                        : "no free space");
                continue;
            }
            taking = id;
            ctx.actions().questAccept(id);
            at = now;
            return true;
        }
        step = Step.CLOSING;
        at = now + ctx.pause(1_500, 5_000);
        return true;
    }

    private static String status(int s) {
        return switch (s) {
            case Quests.NOT_ACCEPTABLE -> "cannot take — limit or condition";
            case Quests.RUNNING -> "already running";
            case Quests.COMPLETED -> "already completed";
            default -> "status " + s;
        };
    }

    private boolean closing(long now) {
        if (now < at) {
            return true;
        }
        ctx.actions().questGiverClosed(giver);
        log.info("Quest giver: taken {}{}", taken.size(), taken.isEmpty() ? "" : " " + taken);
        step = Step.DONE;
        return false;
    }

    private boolean fail(String reason) {
        why = reason;
        step = Step.FAILED;
        log.warn("Quests: {}", reason);
        return false;
    }

    static String describe(Quests.Quest q) {
        return String.join("; ", q.leaves().stream().map(c -> {
            String t = QuestTexts.condition(c);
            return c.target() > 0 && !QuestTexts.isTime(c) && c.type() != Quests.AVOID_DEATH ? t + " " + (long) c.target() : t;
        }).toList());
    }

    /**
     * The own company's maps with a quest giver (x-1, x-4, x-5, x-8) with a way there, nearest
     * first by jumps (live 2026-11-12 on ru1: from 1-3 the bot flew 6 jumps to 2-8 with 2-1 three away); the map the
     * ship is on comes first when a giver is in sight there. The next one is tried when one has no quest giver.
     */
    private List<Integer> bases(WorldSnapshot.Hero h) {
        List<int[]> found = new ArrayList<>(); // {map, jumps, order}
        List<String> names = new ArrayList<>(List.of(h.factionId() + "-8", h.factionId() + "-1", h.factionId() + "-4",
                h.factionId() + "-5"));
        // and the maps the bot saw a giver on (5-2, if it has one), not another company's
        for (int map : givers) {
            String n = ctx.maps().info(map).name();
            if (!names.contains(n) && !enemy(n, h.factionId())) {
                names.add(n);
            }
        }
        boolean giverHere = ctx.world().get().assets().values().stream().anyMatch(a -> a.type() == GIVER_TYPE);
        if (giverHere) {
            found.add(new int[] {h.mapId(), -1, -1});
        }
        for (int i = 0; i < names.size(); i++) {
            MapCatalog.MapInfo m = ctx.maps().byName(names.get(i));
            if (m == null || giverHere && m.id() == h.mapId()) {
                continue;
            }
            int jumps;
            if (m.id() == h.mapId()) {
                jumps = 0;
            } else {
                List<?> route = orbit.bot.nav.Router.route(ctx.maps(), h.mapId(), h.x(), h.y(), m.id(), h.factionId(),
                        h.level() > 0 ? h.level() : Integer.MAX_VALUE);
                if (route.isEmpty()) {
                    continue;
                }
                jumps = route.size();
            }
            found.add(new int[] {m.id(), jumps, i});
        }
        found.sort(java.util.Comparator.<int[]>comparingInt(f -> f[1]).thenComparingInt(f -> f[2]));
        List<Integer> out = new ArrayList<>();
        found.forEach(f -> out.add(f[0]));
        return out;
    }
}
