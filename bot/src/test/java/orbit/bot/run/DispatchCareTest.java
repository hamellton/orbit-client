package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import orbit.config.BotConfig;
import orbit.config.Json;
import orbit.protocol.gen.DispatchCollectRetrieverRequest;
import orbit.protocol.gen.DispatchGetRetrieverListCommand;
import orbit.protocol.gen.DispatchModule;
import orbit.protocol.gen.DispatchSendRetrieverRequest;
import orbit.protocol.gen.DispatchSlotInfoCommand;
import org.junit.jupiter.api.Test;

/** The dispatch by packets as a reference behaviour does it, with common limits; R-01 by default. */
class DispatchCareTest {

    static BotConfig config(String json) throws Exception {
        return BotConfig.empty().withModuleSettings(DispatchCare.KEY, (ObjectNode) Json.MAPPER.readTree(json));
    }

    static Sim sim(String json, double credits, double uridium) throws Exception {
        Sim sim = new Sim(config(json), 26, 10_000, 6_000);
        sim.now = 1_000 * Sim.MS; // the world's clock is never 0 (0 is «never told»)
        orbit.protocol.gen.ShipInitializationCommand si = new orbit.protocol.gen.ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 26;
        si.x = 10_000;
        si.y = 6_000;
        si.hitPoints = 100;
        si.hitMax = 100;
        si.credits = credits;
        si.uridium = uridium;
        sim.world.apply(si, sim.now);
        return sim;
    }

    /** The server's lists: {id, slot, seconds} in progress; ids available; free slots of 5. */
    static void lists(Sim sim, int[][] running, int[] available, int free) {
        DispatchGetRetrieverListCommand a = new DispatchGetRetrieverListCommand();
        a.statusType = (short) DispatchGetRetrieverListCommand.STATUSTYPE_AVAILABLE;
        for (int id : available) {
            DispatchModule m = new DispatchModule();
            m.id = (short) id;
            a.retrieverList.add(m);
        }
        sim.world.apply(a, sim.now);
        DispatchGetRetrieverListCommand p = new DispatchGetRetrieverListCommand();
        p.statusType = (short) DispatchGetRetrieverListCommand.STATUSTYPE_IN_PROGRESS;
        for (int[] r : running) {
            DispatchModule m = new DispatchModule();
            m.id = (short) r[0];
            m.slotId = (short) r[1];
            m.duration = r[2];
            p.retrieverList.add(m);
        }
        sim.world.apply(p, sim.now);
        DispatchSlotInfoCommand s = new DispatchSlotInfoCommand();
        s.availableSlotCount = (short) free;
        s.currentMaxSlotCount = 5;
        sim.world.apply(s, sim.now);
    }

    /** The server's slot count after the lists (the helper above says 5). */
    static void slots(Sim sim, int free, int max) {
        DispatchSlotInfoCommand s = new DispatchSlotInfoCommand();
        s.availableSlotCount = (short) free;
        s.currentMaxSlotCount = (short) max;
        sim.world.apply(s, sim.now);
    }

    /**
     * A server that sells slots: each list request answered with {@code max[0]} slots, all busy with R-01; a bought slot
     * raises it and takes its price from the uridium.
     */
    static int buyRun(Sim sim, DispatchCare d, long ms, int[] max) {
        int bought = 0;
        for (long t = 0; t < ms; t += 100) {
            int before = sim.sent.size();
            d.tick();
            for (orbit.protocol.Packet p : List.copyOf(sim.sent.subList(before, sim.sent.size()))) {
                if (p instanceof orbit.protocol.gen.DispatchBuySlotRequest) {
                    long price = DispatchCare.SLOT_PRICES[max[0]];
                    max[0]++;
                    bought++;
                    orbit.protocol.gen.AttributeCreditsUpdateCommand u = new orbit.protocol.gen.AttributeCreditsUpdateCommand();
                    u.credits = (int) sim.world.snapshot(sim.now).hero().credits();
                    u.uridium = (int) (sim.world.snapshot(sim.now).hero().uridium() - price);
                    sim.world.apply(u, sim.now);
                }
                if (p instanceof orbit.protocol.gen.DispatchGetRetrieverListRequest) {
                    int[][] running = new int[max[0]][];
                    for (int i = 0; i < max[0]; i++) {
                        running[i] = new int[] {13, i + 1, 9_000};
                    }
                    lists(sim, running, new int[] {13}, 0);
                    slots(sim, 0, max[0]);
                }
            }
            sim.now += 100 * Sim.MS;
        }
        return bought;
    }

    @Test
    void theSlotsAboveTheFreeTwoAreBoughtFromTheUridiumMarkAndNeverBelowIt() throws Exception {
        assertEquals(400_000, DispatchCare.slotNeed(400_000, 2));
        assertEquals(350_000, DispatchCare.slotNeed(400_000, 3), "the 3rd cost 50 000: the 4th from 350 000");
        assertEquals(250_000, DispatchCare.slotNeed(400_000, 4), "the 5th from 250 000, 150 000 left after it");
        assertEquals(100_000, DispatchCare.slotNeed(100_000, 4), "never below the slot's own price");

        String on = "{\"enabled\":true,\"count\":5,\"buySlotsAbove\":400000,\"buySlotsUpTo\":5}";
        Sim rich = sim(on, 10_000_000, 400_000);
        int[] max = {2};
        assertEquals(3, buyRun(rich, new DispatchCare(rich.ctx), 120_000, max), "all three at 400 000");
        assertEquals(5, max[0]);
        assertEquals(150_000, rich.world.snapshot(rich.now).hero().uridium(), 0.1);

        Sim poor = sim(on, 10_000_000, 399_999);
        assertEquals(0, buyRun(poor, new DispatchCare(poor.ctx), 60_000, new int[] {2}), "below the mark: none");

        Sim half = sim(on, 10_000_000, 350_000);
        assertEquals(2, buyRun(half, new DispatchCare(half.ctx), 60_000, new int[] {3}),
                "an account with the 3rd slot already: the 4th from 350 000, then the 5th at 250 000");
        Sim short3 = sim(on, 10_000_000, 349_999);
        assertEquals(0, buyRun(short3, new DispatchCare(short3.ctx), 60_000, new int[] {3}), "3 slots, below 350 000");

        Sim off = sim("{\"enabled\":true,\"count\":5}", 10_000_000, 2_000_000);
        assertEquals(0, buyRun(off, new DispatchCare(off.ctx), 60_000, new int[] {2}), "off by default");
    }

    /** Ticks, answering each list request with the same lists. */
    static void run(Sim sim, DispatchCare d, long ms, int[][] running, int[] available, int free) {
        for (long t = 0; t < ms; t += 100) {
            int before = sim.sent.size();
            d.tick();
            if (sim.sent.subList(before, sim.sent.size()).stream()
                    .anyMatch(p -> p instanceof orbit.protocol.gen.DispatchGetRetrieverListRequest)) {
                lists(sim, running, available, free);
            }
            sim.now += 100 * Sim.MS;
        }
    }

    static List<Integer> sent(Sim sim) {
        return sim.sent.stream().filter(p -> p instanceof DispatchSendRetrieverRequest)
                .map(p -> ((DispatchSendRetrieverRequest) p).dispatchId).toList();
    }

    @Test
    void theNumbersAreTheClients() {
        assertEquals(13, DispatchCare.byName("R-01").id());
        assertEquals(16, DispatchCare.byName("r-04").id());
        assertEquals(200_000, DispatchCare.byName("R-01").credits());
        assertEquals(1, DispatchCare.byName("R-04").permits());
    }

    @Test
    void aFinishedOneIsCollectedAndTheChosenOneSentIntoTheFreeSlot() throws Exception {
        Sim sim = sim("{\"enabled\":true}", 1_000_000, 0);
        DispatchCare d = new DispatchCare(sim.ctx);
        run(sim, d, 10_000, new int[][] {{13, 2, 0}}, new int[] {13, 14}, 1);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof DispatchCollectRetrieverRequest c && c.slotId == 2),
                "slot 2 collected");
        assertTrue(sent(sim).isEmpty(), "the slot not free before the server says so");
        run(sim, d, 10_000, new int[][] {}, new int[] {13, 14}, 1); // collected: the slot free
        assertEquals(13, sent(sim).getFirst(), "R-01 by default");
    }

    @Test
    void notMoreThanTheCountNorWithoutTheMoneyNorInTheEscort() throws Exception {
        Sim full = sim("{\"enabled\":true,\"retriever\":\"R-04\",\"count\":2}", 0, 100_000);
        run(full, new DispatchCare(full.ctx), 15_000, new int[][] {{16, 1, 9_000}, {16, 2, 9_000}}, new int[] {16}, 3);
        assertTrue(sent(full).isEmpty(), "two R-04 at work already");
        Sim poor = sim("{\"enabled\":true,\"retriever\":\"R-04\"}", 0, 4_000);
        run(poor, new DispatchCare(poor.ctx), 15_000, new int[][] {}, new int[] {16}, 5);
        assertTrue(sent(poor).isEmpty(), "R-04 costs 5 000 uridium");
        Sim escort = sim("{\"enabled\":true}", 1_000_000, 0);
        orbit.protocol.gen.ShipInitializationCommand si = new orbit.protocol.gen.ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 430;
        si.hitPoints = 100;
        si.hitMax = 100;
        si.credits = 1_000_000;
        escort.world.apply(si, escort.now);
        run(escort, new DispatchCare(escort.ctx), 15_000, new int[][] {}, new int[] {13}, 5);
        assertTrue(escort.sent.isEmpty(), "nothing on an escort map");
    }

    static void message(Sim sim, int type) {
        orbit.protocol.gen.DispatchMessageCommand m = new orbit.protocol.gen.DispatchMessageCommand();
        m.messageType = (short) type;
        sim.world.apply(m, sim.now);
    }

    @Test
    void theServersRefusalStopsTheSendingAWhile() throws Exception {
        Sim sim = sim("{\"enabled\":true}", 1_000_000, 0);
        DispatchCare d = new DispatchCare(sim.ctx);
        run(sim, d, 100, new int[][] {}, new int[] {13}, 0); // the care has begun
        message(sim, orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_NO_RESOURCE);
        run(sim, d, 20_000, new int[][] {}, new int[] {13}, 5);
        assertTrue(sent(sim).isEmpty(), "refused: no send for 30 min");
    }

    @Test
    void aRefusalOfAnEarlierSessionHoldsNothing() throws Exception {
        Sim sim = sim("{\"enabled\":true}", 1_000_000, 0);
        message(sim, orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_NO_RESOURCE);
        sim.now += 60_000 * Sim.MS;
        run(sim, new DispatchCare(sim.ctx), 20_000, new int[][] {}, new int[] {13}, 5); // a new session's care
        assertEquals(13, sent(sim).getFirst(), "the old refusal is not this session's");
    }

    @Test
    void aRefusedCollectWaitsAMinuteAndTheSendingGoesOn() throws Exception {
        Sim sim = sim("{\"enabled\":true}", 1_000_000, 0);
        DispatchCare d = new DispatchCare(sim.ctx);
        run(sim, d, 3_000, new int[][] {{13, 2, 0}}, new int[] {13}, 1);
        long collects = sim.sent.stream().filter(p -> p instanceof DispatchCollectRetrieverRequest).count();
        assertEquals(1, collects, "collected once");
        message(sim, orbit.protocol.gen.DispatchMessageCommand.MESSAGETYPE_DISPATCH_ERROR_COLLECT);
        run(sim, d, 30_000, new int[][] {{13, 2, 0}}, new int[] {13}, 1);
        assertEquals(1, sim.sent.stream().filter(p -> p instanceof DispatchCollectRetrieverRequest).count(),
                "the refused collect waits a minute");
        assertEquals(13, sent(sim).getFirst(), "the free slot is sent into meanwhile");
        run(sim, d, 40_000, new int[][] {{13, 2, 0}}, new int[] {13}, 0);
        assertTrue(sim.sent.stream().filter(p -> p instanceof DispatchCollectRetrieverRequest).count() >= 2,
                "collected again after the minute");
    }

    @Test
    void onlyTheListInProgressIsAskedAndNotMoreOftenThanAMinute() throws Exception {
        // the official client asks statusType 1 only; no answer — no new ask for a minute (live 2026-11-19: every 2 s)
        Sim sim = sim("{\"enabled\":true}", 1_000_000, 0);
        DispatchCare d = new DispatchCare(sim.ctx);
        for (long t = 0; t < 30_000; t += 100) {
            d.tick();
            sim.now += 100 * Sim.MS;
        }
        List<orbit.protocol.gen.DispatchGetRetrieverListRequest> asks = sim.sent.stream()
                .filter(p -> p instanceof orbit.protocol.gen.DispatchGetRetrieverListRequest)
                .map(p -> (orbit.protocol.gen.DispatchGetRetrieverListRequest) p).toList();
        assertEquals(1, asks.size(), "once in 30 s with no answer");
        assertEquals(1, asks.getFirst().statusType);
    }

    @Test
    void offByDefault() throws Exception {
        Sim sim = sim("{}", 1_000_000, 0);
        run(sim, new DispatchCare(sim.ctx), 10_000, new int[][] {}, new int[] {13}, 5);
        assertTrue(sim.sent.isEmpty());
    }
}
