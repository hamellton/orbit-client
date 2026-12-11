package orbit.bot.run;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import orbit.config.BotConfig;
import orbit.world.WorldSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The dispatch's retrievers (as other bots run them), by packets as a reference behaviour does —
 * no window: the list in progress asked every {@link #REFRESH_MS} ({@code DispatchGetRetrieverListRequest} 1 — the
 * official client asks only this one; the server answers it with {@code DispatchSlotInfoCommand}, and the retrievers one
 * may send are the client's own definitions, no list of them comes — live 2026-11-19: waited for one, asked every
 * 2 s, nothing done), a finished one collected ({@code DispatchCollectRetrieverRequest}), into a free slot the chosen retriever
 * sent ({@code DispatchSendRetrieverRequest}) — the common dispatch limits: no more of it in progress than
 * {@code count}, its price checked first, {@code freeSlots} left unused (a reference behaviour); at most one action every
 * {@link #ACTION_MS}, a human's pace. Optional: a running one finished at once for a quick coupon ({@code instant}).
 * Never in a gate or the Mimesis escort (a common "only outside gates" rule). The server's refusal (no resource, no
 * slot) — no new send for {@link #REFUSED_MS}.
 *
 * <p>Settings {@code modules.dispatch}: {@code enabled} (false), {@code retriever} («R-01», 200 000 credits),
 * {@code count} (5), {@code freeSlots} (0), {@code instant} (false), {@code keepCredits} (0: credits left after a send),
 * {@code buySlotsAbove} (0 = never: uridium from which the slots above the free two are bought, see {@link #buySlot}),
 * {@code buySlotsUpTo} (5).
 */
public final class DispatchCare {

    private static final Logger log = LoggerFactory.getLogger(DispatchCare.class);

    public static final String KEY = "dispatch";
    static final long REFRESH_MS = 60_000;
    static final long ACTION_MS = 4_000;
    static final long AFTER_ACTION_MS = 2_000;
    static final long REFUSED_MS = 30 * 60_000;
    /** A refused collect is tried again after this; it never holds the sending (live 2026-12-11: five slots idle 30 min). */
    static final long COLLECT_RETRY_MS = 60_000;
    /**
     * The game counts a slot's time down from when the list came: collected once it is at 0, never before (it was a second
     * before). A collect refused 19 s after the list showed 0:00 went through 4 s later (live 2026-12-11): the server's own
     * moment, so such a refusal only makes the collect wait {@link #COLLECT_RETRY_MS}.
     */
    static final double DONE_WITHIN_S = 0;

    /** A retriever as the client defines it (DispatchRetrieverDefinition, 2026-11-04): number, name, price, hours. */
    public record Kind(int id, String name, long credits, long uridium, int permits, int permitsPlus, double hours) {

        public String label() {
            StringBuilder s = new StringBuilder(name).append(" — ");
            if (credits > 0) {
                s.append(String.format("%,d", credits).replace(',', ' ')).append(" credits");
            } else {
                s.append(String.format("%,d", uridium).replace(',', ' ')).append(" uridium");
            }
            if (permits > 0) {
                s.append(" + Permit");
            }
            if (permitsPlus > 0) {
                s.append(" + Permit+");
            }
            return s.append(", ").append(hours % 1 == 0 ? String.valueOf((int) hours) : String.valueOf(hours)).append(" h")
                    .toString();
        }
    }

    public static final List<Kind> KINDS = kinds();

    /** The game's slots at most. */
    static final int MAX_SLOTS = 5;
    /**
     * Uridium price of slots 1–5 as the client knows them ({@code DispatchDefaultList.getSlotCost}, build 2026-11-04; the
     * server may send others in {@code DispatchSlotCostCommand}, which no recording or live session has shown).
     */
    static final long[] SLOT_PRICES = {0, 0, 50_000, 100_000, 100_000};

    /**
     * Uridium the account must hold to buy the next slot: {@code above} less what the slots it already has above the free
     * ones cost — a count of the account's own slots, so buying one never stops the next (400 000: the 3rd at 400 000,
     * the 4th at 350 000, the 5th at 250 000, 150 000 left), and no flag is kept anywhere; never below the slot's price.
     */
    static long slotNeed(long above, int slots) {
        long spent = 0;
        for (int i = 0; i < Math.min(slots, MAX_SLOTS); i++) {
            spent += SLOT_PRICES[i];
        }
        return Math.max(SLOT_PRICES[Math.min(slots, MAX_SLOTS - 1)], above - spent);
    }

    private static List<Kind> kinds() {
        List<Kind> out = new java.util.ArrayList<>();
        String[] series = {"A", "B", "R"};
        int[] base = {0, 6, 12};
        long[][] price = {{200_000, 0, 0, 0}, {0, 2_000, 0, 0}, {0, 2_000, 1, 0}, {0, 5_000, 1, 0}, {0, 10_000, 1, 0},
            {0, 10_000, 0, 1}};
        double[] hours = {3, 6, 6, 9, 12, 12}; // the client's durations: 10 800 … 43 200 s
        for (int s = 0; s < series.length; s++) {
            for (int t = 1; t <= 6; t++) {
                long[] p = price[t - 1];
                out.add(new Kind(base[s] + t, series[s] + "-0" + t, p[0], p[1], (int) p[2], (int) p[3],
                        hours[t - 1]));
            }
        }
        out.add(new Kind(19, "H-03", 0, 5_000, 1, 0, 5));
        out.add(new Kind(20, "H-04", 0, 10_000, 1, 0, 7));
        out.add(new Kind(21, "H-05", 0, 15_000, 1, 0, 9));
        return List.copyOf(out);
    }

    public static Kind byName(String name) {
        String n = name == null ? "" : name.strip().toUpperCase(java.util.Locale.ROOT);
        return KINDS.stream().filter(k -> k.name().equals(n)).findFirst().orElse(null);
    }

    static Kind byId(int id) {
        return KINDS.stream().filter(k -> k.id() == id).findFirst().orElse(null);
    }

    private final BotContext ctx;
    private long askedAt = Long.MIN_VALUE / 2;
    private long actedAt = Long.MIN_VALUE / 2;
    private long refusedUntil = Long.MIN_VALUE / 2;
    /** A refused collect: the next collect waits till then; the sending goes on. */
    private long collectAfter = Long.MIN_VALUE / 2;
    /** The server's message already there when this session's care began is old news (the account's state outlives it). */
    private boolean primed;
    /** When a slot was last bought ({@code MIN} never): the next waits for the server's new slot count. */
    private long boughtAt = Long.MIN_VALUE / 2;
    private final Map<String, String> told = new LinkedHashMap<>();
    private long messageSeen;

    DispatchCare(BotContext ctx) {
        this.ctx = ctx;
    }

    static JsonNode settings(BotConfig c) {
        JsonNode s = c.modules().get(KEY);
        return s != null ? s : com.fasterxml.jackson.databind.node.MissingNode.getInstance();
    }

    /** A retriever asked once by another part of the bot (a Galaxy Trek mission), {@code null} none. */
    private volatile Kind wanted;
    private volatile String wantedWhy;

    /**
     * Sends {@code name} once into a free slot at the next chance, over the config's own retriever and count (the
     * price and permit checks stay); works even with the config's dispatch off. A name not known — ignored.
     */
    public void want(String name, String why) {
        Kind k = byName(name);
        if (k != null && wanted == null) {
            wanted = k;
            wantedWhy = why;
        }
    }

    /** Whether a retriever asked by {@link #want} still waits for a slot. */
    public boolean wanting() {
        return wanted != null;
    }

    void tick() {
        BotConfig c = ctx.config().get();
        JsonNode s = settings(c);
        if (!s.path("enabled").asBoolean(false) && wanted == null) {
            return;
        }
        WorldSnapshot w = ctx.world().get();
        WorldSnapshot.Hero h = w.hero();
        if (h.id() == 0 || w.death() != null || orbit.config.GateCatalog.instanced(h.mapId())) {
            return; // not in a gate or the escort (no window there, the common "only outside gates" rule)
        }
        long now = ctx.now();
        WorldSnapshot.Dispatch d = w.gates().dispatch();
        if (!primed) {
            primed = true;
            messageSeen = d.messageNanos(); // a refusal of an earlier session must not hold this one (live 2026-12-11)
        }
        message(d, now);
        if (ms(now - actedAt) < ACTION_MS) {
            return;
        }
        // the list in progress: at the start, every minute, and a moment after each action — never more often (no answer
        // is no reason to ask again soon)
        boolean due = ms(now - askedAt) > REFRESH_MS || actedAt > askedAt && ms(now - actedAt) > AFTER_ACTION_MS;
        if (due) {
            ctx.actions().dispatchList(1);
            askedAt = now;
            return;
        }
        if (d.inProgressNanos() == 0 || d.inProgressNanos() < askedAt) {
            if (ms(now - askedAt) > 20_000) {
                tell("noanswer", "Dispatch: the server did not answer the slot request — will ask in a minute");
            }
            return; // the answer to the last ask not here yet
        }
        state(d, now);
        // finished ones: collected one at a time
        for (WorldSnapshot.Retriever r : d.inProgress()) {
            double left = r.duration() - (now - d.inProgressNanos()) / 1e9;
            if (r.slotId() > 0 && left <= DONE_WITHIN_S && now >= collectAfter) {
                Kind k = byId(r.id());
                log.info("Dispatch: collecting {} from slot {}", k != null ? k.name() : "№" + r.id(), r.slotId());
                ctx.actions().dispatchCollect(r.slotId());
                actedAt = now;
                return;
            }
        }
        if (buySlot(s, d, h, now)) {
            return;
        }
        if (s.path("instant").asBoolean(false)) {
            WorldSnapshot.Retriever r = d.inProgress().stream().filter(x -> x.slotId() > 0).findFirst().orElse(null);
            if (r != null && now >= refusedUntil) {
                log.info("Dispatch: instantly finishing slot {} (Quick Coupon)", r.slotId());
                ctx.actions().dispatchInstant(r.slotId());
                actedAt = now;
                return;
            }
        }
        send(s, d, h, w, now);
    }

    private void send(JsonNode s, WorldSnapshot.Dispatch d, WorldSnapshot.Hero h, WorldSnapshot w, long now) {
        Kind asked = wanted;
        Kind k = asked != null ? asked : byName(s.path("retriever").asText("R-01"));
        if (k == null) {
            tell("kind", "Dispatch: retriever «" + s.path("retriever").asText() + "» unknown — not sending");
            return;
        }
        int free = d.freeSlots() >= 0 ? d.freeSlots()
                : Math.max(0, (d.maxSlots() > 0 ? d.maxSlots() : 1) - d.inProgress().size());
        if (free - Math.max(0, s.path("freeSlots").asInt(0)) <= 0 || now < refusedUntil) {
            return;
        }
        long running = d.inProgress().stream().filter(r -> r.id() == k.id()).count();
        if (asked == null && running >= Math.max(1, s.path("count").asInt(5))) {
            return;
        }
        // keepCredits: credits left after the price (0 by default; the leveling configs keep their reserve and the next
        // equipment purchase, the chosen setting)
        long keep = Math.max(0, s.path("keepCredits").asLong(0));
        if (k.credits() > 0 && h.credits() >= 0 && h.credits() < k.credits() + keep
                || k.uridium() > 0 && h.uridium() >= 0 && h.uridium() < k.uridium()) {
            tell("money", "Dispatch: for " + k.label() + " short of " + (k.credits() > 0 ? "credits" : "uridium"));
            if (asked != null) {
                wanted = null;
            }
            return;
        }
        if (lacking(w, "resource_collectable_permit", k.permits()) || lacking(w, "resource_collectable_permit-plus",
                k.permitsPlus())) {
            tell("permit", "Dispatch: for " + k.name() + " no Permit" + (k.permitsPlus() > 0 ? "+" : ""));
            if (asked != null) {
                wanted = null; // nothing to spend: the asker sees it and asks again later
            }
            return;
        }
        told.clear();
        if (asked != null) {
            wanted = null;
            log.info("Dispatch: sending {} for {} (free slots {})", k.label(), wantedWhy, free);
            ctx.actions().dispatchSend(k.id());
            actedAt = now;
            return;
        }
        log.info("Dispatch: sending {} (free slots {}, in progress such {})", k.label(), free, running);
        ctx.actions().dispatchSend(k.id());
        actedAt = now;
    }

    /**
     * The next slot bought ({@code DispatchBuySlotRequest}, as the client's «add slot» button) while the account has fewer
     * than {@code buySlotsUpTo} and holds {@link #slotNeed} uridium; off with {@code buySlotsAbove} 0 (the default). The
     * slot count is the server's ({@code DispatchSlotInfoCommand}); after a purchase nothing more until a newer one came.
     */
    private boolean buySlot(JsonNode s, WorldSnapshot.Dispatch d, WorldSnapshot.Hero h, long now) {
        long above = s.path("buySlotsAbove").asLong(0);
        int upTo = Math.min(MAX_SLOTS, s.path("buySlotsUpTo").asInt(MAX_SLOTS));
        int slots = d.maxSlots();
        if (above <= 0 || slots <= 0 || slots >= upTo || h.uridium() < 0 || now < refusedUntil
                || d.slotsNanos() <= boughtAt) {
            return false;
        }
        long need = slotNeed(above, slots);
        long price = SLOT_PRICES[slots];
        if (h.uridium() < need) {
            tell("slot", "Dispatch: slot " + (slots + 1) + " (" + String.format("%,d", price).replace(',', ' ')
                    + " uridium) is bought at " + String.format("%,d", need).replace(',', ' ')
                    + " uridium; not yet"); // a wait, not a purchase (the old «bought from» read as one)
            return false;
        }
        log.info("Dispatch: buying slot {} for {} uridium (uridium {}, slots {})", slots + 1,
                String.format("%,d", price).replace(',', ' '), String.format("%,d", (long) h.uridium()).replace(',', ' '), slots);
        ctx.actions().dispatchBuySlot();
        actedAt = now;
        boughtAt = now;
        return true;
    }

    /** The slots as the server told them, once each time they change: how many, what runs, the soonest end. */
    private void state(WorldSnapshot.Dispatch d, long now) {
        StringBuilder s = new StringBuilder("Dispatch: slots ").append(d.maxSlots() >= 0 ? d.maxSlots() : "?")
                .append(", free ").append(d.freeSlots() >= 0 ? d.freeSlots() : "?");
        if (!d.inProgress().isEmpty()) {
            Map<String, Integer> kinds = new LinkedHashMap<>();
            double soonest = Double.MAX_VALUE;
            for (WorldSnapshot.Retriever r : d.inProgress()) {
                Kind k = byId(r.id());
                kinds.merge(k != null ? k.name() : "№" + r.id(), 1, Integer::sum);
                soonest = Math.min(soonest, r.duration());
            }
            s.append(", busy ");
            kinds.forEach((n, c) -> s.append(n).append(" ×").append(c).append(' '));
            long m = (long) Math.max(0, soonest) / 60;
            s.append("(next in ").append(m / 60).append(':').append(String.format("%02d", m % 60)).append(')');
        }
        tell("state", s.toString().strip());
    }

    /** A resource the inventory counts and has fewer of than needed (one it does not count is not judged). */
    private static boolean lacking(WorldSnapshot w, String id, int need) {
        if (need <= 0) {
            return false;
        }
        Double have = w.inventory().resources().get(id);
        return have != null && have < need;
    }

    /** The server's word: a refusal stops the sending a while. */
    private void message(WorldSnapshot.Dispatch d, long now) {
        if (d.messageNanos() == 0 || d.messageNanos() == messageSeen) {
            return;
        }
        messageSeen = d.messageNanos();
        String why = switch (d.message()) {
            case orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_NO_RESOURCE -> "not enough resources";
            case orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_NO_SLOT -> "no free slot";
            case orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_SEND_RETRIEVER -> "sending failed";
            case orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_COLLECT -> "could not collect";
            case orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_NOT_READY -> "not ready yet";
            case orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_MAX_SLOT -> "no more slots to buy";
            default -> null;
        };
        if (d.message() == orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_SUCCESS_ADD_SLOT) {
            log.info("Dispatch: slot bought");
        }
        if (d.message() == orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_COLLECT
                || d.message() == orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_NOT_READY) {
            collectAfter = now + COLLECT_RETRY_MS * 1_000_000; // only the collect waits: the sending goes on
            log.warn("Dispatch: server refused — {}; collecting again in {} min", why, COLLECT_RETRY_MS / 60_000);
        } else if (why != null) {
            refusedUntil = now + REFUSED_MS * 1_000_000;
            log.warn("Dispatch: server refused — {}; again in {} min", why, REFUSED_MS / 60_000);
        }
    }

    private void tell(String key, String text) {
        if (!text.equals(told.get(key))) {
            told.put(key, text);
            log.info(text);
        }
    }

    private static long ms(long nanos) {
        return nanos / 1_000_000;
    }
}
