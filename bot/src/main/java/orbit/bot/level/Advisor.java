package orbit.bot.level;

import java.util.ArrayList;
import java.util.List;

/**
 * The leveling advisor (docs/LEVELING.md): from the account's state and the plan, the goal to work on now, what it
 * lacks and what the bot would buy. A pure function: it buys, fits and switches nothing.
 */
public final class Advisor {

    private Advisor() {
    }

    /** A purchase the advisor would make: {@code amount} × {@code item} at {@code price} each. */
    public record Purchase(String item, int amount, long price, boolean uridium) {

        public long total() {
            return price * amount;
        }
    }

    /**
     * The advice.
     *
     * @param goal     the goal to work on ({@code null}: every goal of the plan is done)
     * @param done     the goals done before it, by id
     * @param missing  units still lacking (items to get, or 1 for a ship); 0 when only fitting is left or unknown
     * @param refit    items owned but not in the slots: to be fitted, no purchase needed
     * @param purchase what the bot would buy now ({@code null}: nothing affordable or nothing to buy)
     * @param text     the advice in words, for the leveling log
     */
    public record Advice(LevelPlan.Goal goal, List<String> done, int missing, int refit, Purchase purchase, String text,
                         Purchase other) {

        public Advice(LevelPlan.Goal goal, List<String> done, int missing, int refit, Purchase purchase, String text) {
            this(goal, done, missing, refit, purchase, text, null);
        }
    }

    /** A goal's check against the state. */
    record Check(boolean done, boolean known, int missing, int refit, String detail) {
    }

    public static Advice advise(AccountState s, LevelPlan plan) {
        Advice main = chain(s, plan);
        List<String> side = new ArrayList<>();
        for (LevelPlan.Goal g : plan.goals()) {
            if (g.side()) {
                Check c = check(s, g);
                side.add(g.id() + " «" + g.title() + "»: " + (c.done() ? "yes" : c.known() ? c.detail() : "cannot check ("
                        + c.detail() + ")") + (c.done() || g.auction().isEmpty() ? "" : ", auction: " + String.join(", ", g.auction())));
            }
        }
        Purchase other = otherCurrency(s, plan, main);
        if (other == null) {
            other = sideBuy(s, plan);
        }
        String text = main.text() + (other == null ? "" : " | in the other currency I would buy " + other.amount() + " × " + other.item()
                + " for " + other.total() + (other.uridium() ? " uridium" : " credits"))
                + (side.isEmpty() ? "" : " | along the way: " + String.join("; ", side));
        return new Advice(main.goal(), main.done(), main.missing(), main.refit(), main.purchase(), text, other);
    }

    /**
     * The other currency's purchase: while the current goal waits for one currency (credits for the scalpels), the next
     * goal of the chain bought with the other (uridium for the G3N-7900) is bought when affordable — the uridium does not
     * lie idle (live 2026-11-25: 727 uridium while the first goal needed 4 million credits).
     */
    static Purchase otherCurrency(AccountState s, LevelPlan plan, Advice main) {
        if (main.goal() == null || main.goal().buy() == null) {
            return null;
        }
        boolean waitsFor = main.goal().buy().uridium();
        boolean after = false;
        for (LevelPlan.Goal g : plan.goals()) {
            if (g.side()) {
                continue;
            }
            if (g == main.goal()) {
                after = true;
                continue;
            }
            if (!after || g.buy() == null || g.buy().uridium() == waitsFor) {
                continue;
            }
            if (g.buy().needs() != null && owned(s, needs(g.buy().needs())) == 0) {
                continue; // waits for another item first (the Moth after the resource collector gear)
            }
            Check c = check(s, g);
            if (!c.known()) {
                return null; // the chain is not known past here
            }
            if (c.done() || c.missing() <= 0) {
                continue;
            }
            long money = g.buy().uridium() ? s.uridium() : s.credits();
            long reserve = g.buy().uridium() ? plan.reserveUridium() : plan.reserveCredits();
            long free = Math.max(0, money - reserve);
            int can = (int) Math.min(c.missing(), g.buy().price() <= 0 ? 0 : free / g.buy().price());
            return can > 0 ? new Purchase(g.buy().item(), can, g.buy().price(), g.buy().uridium()) : null;
        }
        return null;
    }

    /** A purchase's {@code needs}: any one of the items, comma-separated («equipment_petgear_g-ar1@2,…@3»). */
    static java.util.Set<String> needs(String list) {
        java.util.Set<String> out = new java.util.HashSet<>();
        for (String x : list.split(",")) {
            if (!x.isBlank()) {
                out.add(x.strip());
            }
        }
        return out;
    }

    /** The goal is done for the account (its check passes). */
    public static boolean done(AccountState s, LevelPlan.Goal g) {
        return check(s, g).done();
    }

    /** The goal whose ships open the daily Trinity Trials to a starter: a Goliath or better (user's choice). */
    static final String TRINITY_SHIP = "Ц5";
    /** The goal that must be done on that ship too: every laser for credits, enough damage for the arena. */
    static final String TRINITY_LASERS = "Ц1";

    /**
     * The starter may run Trinity Trials every day (docs/LEVELING.md «Trinity»): the active ship is one of
     * {@link #TRINITY_SHIP}'s and {@link #TRINITY_LASERS} is done on it. Once true it stays (TrinityDaily keeps it).
     */
    public static boolean trinityReady(AccountState s, LevelPlan plan) {
        LevelPlan.Goal ship = goal(plan, TRINITY_SHIP);
        LevelPlan.Goal lasers = goal(plan, TRINITY_LASERS);
        return ship != null && lasers != null && s.activeShip() != null && ship.accepted().contains(s.activeShip())
                && done(s, lasers);
    }

    private static LevelPlan.Goal goal(LevelPlan plan, String id) {
        return plan.goals().stream().filter(g -> g.id().equals(id)).findFirst().orElse(null);
    }

    /** The pilot's level from which the farm stage may begin (x-8 and the pirate maps open at 12). */
    public static final int FARM_LEVEL = 12;
    /**
     * The kit the farm stage waits for (the user's choice 2026-12-01): every laser for credits on the ship (Ц1), the
     * G3N-7900 in every generator (Ц3), a laser for credits in each drone (Ц4а) and 8 Iris (Ц6).
     */
    static final List<String> FARM_KIT = List.of("Ц1", "Ц3", "Ц4а", "Ц6");

    /**
     * What keeps the starter from the farm stage (docs/LEVELING.md «Этап фарма»): {@code null} once the pilot is
     * {@link #FARM_LEVEL} or higher and every goal of {@link #FARM_KIT} is done — then no quests, Kristallin and Kristallon
     * on x-6/x-7.
     */
    public static String farmStageMissing(AccountState s, LevelPlan plan) {
        List<String> lacking = new ArrayList<>();
        if (s.level() < FARM_LEVEL) {
            lacking.add("level " + s.level() + " of " + FARM_LEVEL);
        }
        for (String id : FARM_KIT) {
            LevelPlan.Goal g = goal(plan, id);
            if (g != null && !done(s, g)) {
                lacking.add(id);
            }
        }
        return lacking.isEmpty() ? null : String.join(", ", lacking);
    }

    /** The goal the parallel purchases wait for: all lasers for credits (the user's choice 2026-11-26). */
    static final String PARALLEL_AFTER = "Ц1";

    /**
     * A parallel track's purchase (docs/LEVELING.md «План v2»): once {@link #PARALLEL_AFTER} is done, the first side goal
     * with a shop purchase for credits (the Flax, Ц4) not done is bought when the free credits allow — beside the chain.
     */
    static Purchase sideBuy(AccountState s, LevelPlan plan) {
        LevelPlan.Goal after = plan.goals().stream().filter(g -> PARALLEL_AFTER.equals(g.id())).findFirst().orElse(null);
        if (after == null || !check(s, after).done()) {
            return null;
        }
        for (LevelPlan.Goal g : plan.goals()) {
            // credits only: the uridium is the chain's (P.E.T., the gear, the Moth), LF-3 is won on the auction — but a goal
            // with its own floor (minMoney: the Auto Particle Cannon CPU above 300 000 uridium, user's choice 2026-11-29)
            // takes the uridium above it
            if (!g.side() || g.buy() == null || g.buy().uridium() && g.buy().minMoney() <= 0) {
                continue;
            }
            if (g.buy().minMoney() > 0 && (g.buy().uridium() ? s.uridium() : s.credits()) <= g.buy().minMoney()) {
                continue;
            }
            if (g.buy().needs() != null && owned(s, needs(g.buy().needs())) == 0) {
                continue;
            }
            Check c = check(s, g);
            if (!c.known() || c.done() || c.missing() <= 0) {
                continue;
            }
            long money = g.buy().uridium() ? s.uridium() : s.credits();
            long reserve = g.buy().uridium() ? plan.reserveUridium() : plan.reserveCredits();
            long free = Math.max(0, money - reserve);
            int can = (int) Math.min(c.missing(), g.buy().price() <= 0 ? 0 : free / g.buy().price());
            if (can > 0) {
                return new Purchase(g.buy().item(), can, g.buy().price(), g.buy().uridium());
            }
        }
        return null;
    }

    /** The first goal of the chain (side goals left out) not done. */
    private static Advice chain(AccountState s, LevelPlan plan) {
        List<String> done = new ArrayList<>();
        for (LevelPlan.Goal g : plan.goals()) {
            if (g.side()) {
                continue;
            }
            Check c = check(s, g);
            if (c.done()) {
                done.add(g.id());
                continue;
            }
            String head = g.id() + " «" + g.title() + "»";
            if (!c.known()) {
                return new Advice(g, done, 0, 0, null, head + ": cannot check (" + c.detail() + ") — not going further");
            }
            Purchase p = null;
            StringBuilder text = new StringBuilder(head + ": " + c.detail());
            if (c.refit() > 0) {
                text.append("; fit from spares ").append(c.refit());
            }
            if (c.missing() > 0 && g.buy() != null) {
                LevelPlan.Buy b = g.buy();
                long money = b.uridium() ? s.uridium() : s.credits();
                long reserve = b.uridium() ? plan.reserveUridium() : plan.reserveCredits();
                String cur = b.uridium() ? "uridium" : "credits";
                if (money < 0) {
                    text.append("; money unknown — not deciding");
                } else {
                    long free = Math.max(0, money - reserve);
                    int can = (int) Math.min(c.missing(), b.price() <= 0 ? c.missing() : free / b.price());
                    if (can > 0) {
                        p = new Purchase(b.item(), can, b.price(), b.uridium());
                        text.append("; would buy ").append(can).append(" × ").append(b.item()).append(" for ")
                                .append(p.total()).append(' ').append(cur);
                    } else {
                        text.append("; save up another ").append(b.price() - free).append(' ').append(cur)
                                .append(" until the first (price ").append(b.price()).append(", reserve ").append(reserve).append(')');
                    }
                    if (can < c.missing()) {
                        text.append("; for all ").append(c.missing()).append(" need ")
                                .append(Math.max(0, b.price() * c.missing() - free)).append(" beyond the free ones");
                    }
                }
            } else if (c.missing() > 0) {
                text.append("; no purchase in the plan");
            }
            if (!g.auction().isEmpty()) {
                text.append("; auction: ").append(String.join(", ", g.auction()));
            }
            if (!g.farm().isEmpty()) {
                text.append("; farm: ").append(g.farm());
            }
            return new Advice(g, done, c.missing(), c.refit(), p, text.toString());
        }
        return new Advice(null, done, 0, 0, null, "all plan goals done");
    }

    static Check check(AccountState s, LevelPlan.Goal g) {
        return switch (g.kind()) {
            case LEVEL -> s.level() <= 0 ? new Check(false, false, 0, 0, "level unknown")
                    : new Check(s.level() >= g.min(), true, 0, 0, "level " + s.level() + " of " + g.min());
            case SHIP -> {
                boolean has = g.accepted().stream().anyMatch(s.ownedShips()::contains);
                yield new Check(has, true, has ? 0 : 1, 0, has ? "yes" : "no ship");
            }
            case FILL -> fill(s, g);
            case HAS -> {
                int n = owned(s, g.accepted());
                int need = Math.max(1, g.min());
                yield new Check(n >= need, true, Math.max(0, need - n), 0, "have " + n + " of " + need);
            }
            case DRONES -> s.drones() < 0 ? new Check(false, false, 0, 0, "drones unknown")
                    : new Check(s.drones() >= g.min(), true, Math.max(0, g.min() - s.drones()), 0,
                            "drones " + s.drones() + " of " + g.min());
            case UNKNOWN -> new Check(false, false, 0, 0, g.why().isEmpty() ? "no check" : g.why());
        };
    }

    /** Items of {@code accepted} the account has: the most any config of the active ship fits (any slotset) plus spares. */
    static int owned(AccountState s, java.util.Set<String> accepted) {
        int most = 0;
        for (var config : s.fitted().values()) {
            int n = 0;
            for (var ids : config.values()) {
                n += (int) ids.stream().filter(accepted::contains).count();
            }
            most = Math.max(most, n);
        }
        return most + s.spareOf(accepted);
    }

    /**
     * Every slot in each config holds an accepted item. One item may stand in both configs, so the items owned are the
     * most any config fits plus the spares; lacking = slots − owned; owned but not fitted somewhere = to refit.
     */
    private static Check fill(AccountState s, LevelPlan.Goal g) {
        int slots = s.slots(g.slotset());
        if (slots <= 0 || s.fitted().isEmpty()) {
            return new Check(false, false, 0, 0, "slots «" + g.slotset() + "» or the ship's equipment are unknown");
        }
        int most = 0;
        int least = slots;
        for (int c : g.configs()) {
            int n = s.fittedOf(c, g.slotset(), g.accepted());
            most = Math.max(most, n);
            least = Math.min(least, n);
        }
        int owned = most + s.spareOf(g.accepted());
        int missing = Math.max(0, slots - owned);
        int refit = Math.max(0, Math.min(slots, owned) - least);
        boolean done = least >= slots;
        return new Check(done, true, missing, refit, "«" + g.slotset() + "»: suitable " + least + "–" + most + " of " + slots
                + " by configs " + g.configs() + ", in reserve " + s.spareOf(g.accepted()));
    }
}
