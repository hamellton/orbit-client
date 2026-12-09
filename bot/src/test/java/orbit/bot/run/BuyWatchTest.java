package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import orbit.config.BotConfig;
import orbit.protocol.gen.ShipInitializationCommand;
import org.junit.jupiter.api.Test;

class BuyWatchTest {

    /** A shop that records purchases. */
    static class FakeShop implements ShopAccess {
        final List<String> bought = new ArrayList<>();

        @Override
        public Map<String, Offer> offers() {
            return Map.of(
                    "ammunition_laser_lcb-10", new Offer("ammunition_laser_lcb-10", 10, false, 30_000),
                    "ammunition_laser_mcb-25", new Offer("ammunition_laser_mcb-25", 25, false, 100_000),
                    "ammunition_rocket_plt-2026", new Offer("ammunition_rocket_plt-2026", 2, true, 10_000));
        }

        @Override
        public Map<String, Offer> boosterOffers() {
            return Map.of("DMG-B01", new Offer("3", 10_000, true, 6), "SHD-B01", new Offer("4", 10_000, true, 6));
        }

        @Override
        public synchronized String buy(String item, int amount) {
            bought.add(item + " x" + amount);
            return "{\"isError\":0}";
        }
    }

    static Sim sim(BotConfig.Buy buy, double credits, double uridium) {
        Sim sim = new Sim(BotConfig.empty().withBuy(buy), 26, 7_500, 3_900);
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 26;
        si.x = 7_500;
        si.y = 3_900;
        si.credits = credits;
        si.uridium = uridium;
        sim.world.apply(si, sim.now);
        sim.menu("ammunition_laser_lcb-10", "ammunition_rocket_plt-2026"); // LCB-10 and PLT-2026 at 10 000 each
        return sim;
    }

    static void runFor(Sim sim, BuyWatch w, long ms) throws InterruptedException {
        for (long t = 0; t < ms; t += 100) {
            w.tick();
            sim.now += 100 * Sim.MS;
            Thread.sleep(1); // the shop thread
        }
        Thread.sleep(200);
    }

    @Test
    void buysOnlyListedItemsWithinTheShopLimitAndKeepsTheMoney() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(
                new BotConfig.BuyRule("ammunition_laser_lcb-10", 20_000, 50_000),    // 10 000 left: buy
                new BotConfig.BuyRule("ammunition_rocket_plt-2026", 5_000, 1_000)),  // 10 000 left: enough
                100_000, 0);
        Sim sim = sim(buy, 400_000, 1_000);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        // 50 000 wanted, 30 000 at most per purchase, 300 000 credits to spend at 10 each = 30 000
        assertEquals(List.of("ammunition_laser_lcb-10 x30000"), shop.bought);
    }

    @Test
    void neverSpendsTheMoneyToKeep() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(new BotConfig.BuyRule("ammunition_laser_lcb-10", 20_000, 50_000)),
                400_000, 0);
        Sim sim = sim(buy, 400_000, 0);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        assertTrue(shop.bought.isEmpty(), shop.bought.toString());
    }

    @Test
    void doesNothingWhenSwitchedOff() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(false, List.of(new BotConfig.BuyRule("ammunition_laser_lcb-10", 20_000, 50_000)),
                0, 0);
        Sim sim = sim(buy, 400_000, 0);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        assertTrue(shop.bought.isEmpty());
    }

    @Test
    void neverBuysBeforeTheGameHasCountedTheItems() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(new BotConfig.BuyRule("ammunition_laser_lcb-10", 20_000, 50_000)),
                0, 0);
        Sim sim = new Sim(BotConfig.empty().withBuy(buy), 26, 7_500, 3_900); // logged in, item bar not sent yet
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        assertTrue(shop.bought.isEmpty(), "nothing known, nothing bought: " + shop.bought);
    }

    static void boosters(Sim sim, String lootId, int secondsLeft) {
        orbit.protocol.gen.AttributeBoosterUpdateCommand u = new orbit.protocol.gen.AttributeBoosterUpdateCommand();
        if (lootId != null) {
            orbit.protocol.gen.BoosterPlayerDetailModule d = new orbit.protocol.gen.BoosterPlayerDetailModule();
            d.lootId = lootId;
            d.secondsLeft = secondsLeft;
            u.boostedDetailsUpdate.add(d);
        }
        sim.world.apply(u, sim.now);
    }

    @Test
    void buysAListedBoosterThatRunsOutAndNotOneThatLasts() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 5_000, List.of("DMG-B01", "SHD-B01"), 30);
        Sim sim = sim(buy, 0, 50_000);
        boosters(sim, "booster_dmg-b01", 600);      // 10 minutes left: under 30, buy
        boosters(sim, "booster_shd-b01", 36_000);   // 10 hours left: keep
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        assertEquals(List.of("3 x1"), shop.bought);
    }

    static void sharedBooster(Sim sim, String lootId, boolean remove) {
        orbit.protocol.gen.AttributeBoosterUpdateCommand u = new orbit.protocol.gen.AttributeBoosterUpdateCommand();
        orbit.protocol.gen.BoosterSharedDetailModule d = new orbit.protocol.gen.BoosterSharedDetailModule();
        d.lootId = lootId;
        d.numberOfBoosters = 1;
        (remove ? u.boostedDetailsRemove : u.boostedDetailsUpdate).add(d);
        sim.world.apply(u, sim.now);
    }

    @Test
    void aGroupsSharedBoosterDoesNotHideTheOwnTimedOne() throws Exception {
        // live 2026-12-01 on int7: a shared DMG-B02 (no time) overwrote the own one, the bot bought it every 10 min
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 5_000, List.of("DMG-B02"), 30);
        Sim sim = sim(buy, 0, 50_000);
        boosters(sim, "booster_dmg-b02", 36_000);
        sharedBooster(sim, "booster_dmg-b02", false);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        sharedBooster(sim, "booster_dmg-b02", true); // the group's one goes, the own one stays
        runFor(sim, w, 60_000);
        assertTrue(shop.bought.isEmpty(), "own booster has 10 h left: " + shop.bought);
        assertEquals("player", sim.world.snapshot(sim.now).boosters().active().get("booster_dmg-b02").kind());
    }

    @Test
    void aBoughtBoosterTheGameDoesNotShowIsNotBoughtAgainEveryTenMinutes() throws Exception {
        // live 2026-12-01 on int7: DMG-B02 bought 12 times in a day, each time «0:00:00 left»
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 5_000, List.of("DMG-B01"), 0);
        Sim sim = sim(buy, 0, 500_000);
        boosters(sim, null, 0);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 40_000);
        assertEquals(List.of("3 x1"), shop.bought, "bought once");
        runFor(sim, w, 120_000); // past the 2 min the game may take to show it
        sim.now += 3 * 3_600_000L * Sim.MS;
        runFor(sim, w, 30_000);
        assertEquals(1, shop.bought.size(), "not again every 10 min while the game does not show it: " + shop.bought);
        sim.now += 8 * 3_600_000L * Sim.MS;
        runFor(sim, w, 30_000);
        assertEquals(2, shop.bought.size(), "after 10 h a new one");
    }

    @Test
    void aBoosterTheGameListsWithoutATimeIsNotBoughtWhileListed() throws Exception {
        // a booster the game lists with a count and no time (as a shared one)
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 5_000, List.of("DMG-B01"), 0);
        Sim sim = sim(buy, 0, 500_000);
        sharedBooster(sim, "booster_dmg-b01", false);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 40_000);
        sim.now += 11 * 3_600_000L * Sim.MS;
        runFor(sim, w, 30_000);
        assertTrue(shop.bought.isEmpty(), "on while listed: " + shop.bought);
        sharedBooster(sim, "booster_dmg-b01", true); // the game dropped it
        runFor(sim, w, 30_000);
        assertEquals(1, shop.bought.size(), "gone: bought again");
    }

    @Test
    void theHoldAfterAPurchaseOutlivesARestart(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        // live: a booster the game did not show was bought again at every restart and piled up some 90 hours
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 5_000, List.of("DMG-B01"), 0);
        Sim sim = new Sim(BotConfig.empty().withBuy(buy), 26, 7_500, 3_900, dir);
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 26;
        si.x = 7_500;
        si.y = 3_900;
        si.uridium = 500_000;
        sim.world.apply(si, sim.now);
        sim.menu("ammunition_laser_lcb-10", "ammunition_rocket_plt-2026");
        boosters(sim, null, 0);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 40_000);
        assertEquals(1, shop.bought.size());
        BuyWatch again = new BuyWatch(sim.ctx); // a restart: a new session's watch
        again.setShop(shop);
        runFor(sim, again, 200_000);
        assertEquals(1, shop.bought.size(), "not bought again after the restart: " + shop.bought);
    }

    @Test
    void aBoughtBoosterTheGameShowsRunsItsTimeAsBefore() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 5_000, List.of("DMG-B01"), 0);
        Sim sim = sim(buy, 0, 500_000);
        boosters(sim, null, 0);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 40_000);
        boosters(sim, "booster_dmg-b01", 600); // the game shows it: 10 minutes
        runFor(sim, w, 30_000);
        assertEquals(1, shop.bought.size());
        sim.now += 11 * 60_000L * Sim.MS; // it ran out
        runFor(sim, w, 30_000);
        assertEquals(2, shop.bought.size(), "ran out: bought again as before");
    }

    @Test
    void aLowerReserveInTheConfigBuysAtOnceNotAfterTheWait() throws Exception {
        // live 2026-11-19 on int7: the reserve lowered, the booster still waited for its 10 min
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 45_000, List.of("DMG-B01"), 0);
        Sim sim = sim(buy, 0, 50_000);
        boosters(sim, null, 0);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 45_000);
        assertTrue(shop.bought.isEmpty(), "under the reserve");
        sim.config = sim.config.withBuy(new BotConfig.Buy(true, List.of(), 0, 2_000, List.of("DMG-B01"), 0));
        runFor(sim, w, 3_000);
        assertEquals(List.of("3 x1"), shop.bought, "bought at once after the change");
    }

    @Test
    void noBoosterBeforeTheGameListedThemNorBelowTheUridiumToKeep() throws Exception {
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 45_000, List.of("DMG-B01"), 0);
        Sim sim = sim(buy, 0, 50_000);
        FakeShop shop = new FakeShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 60_000);
        assertTrue(shop.bought.isEmpty(), "boosters not known yet");
        boosters(sim, null, 0); // the game lists none: DMG-B01 has run out
        runFor(sim, w, 60_000);
        assertTrue(shop.bought.isEmpty(), "50 000 - 10 000 is under the 45 000 to keep");
    }

    @Test
    void theShopsBalanceCountsWhenTheGameSendsNone() throws Exception {
        // the game keeps showing 35 000 uridium after a purchase; the shop says 25 000 are left
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(), 0, 20_000, List.of("DMG-B01", "SHD-B01"), 30);
        Sim sim = sim(buy, 0, 35_000);
        boosters(sim, null, 0);
        FakeShop shop = new FakeShop() {
            @Override
            public synchronized String buy(String item, int amount) {
                super.buy(item, amount);
                return "{\"result\":\"success\",\"message\":\"\\u0411\\u0443\\u0441\\u0442\\u0435\\u0440\","
                        + "\"userBalance\":{\"uridium\":25000,\"credits\":100}}";
            }
        };
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 90_000);
        assertEquals(List.of("3 x1"), shop.bought, "25 000 - 10 000 is under the 20 000 to keep: no second booster");
        assertEquals("Бустер", BuyWatch.unescape("\\u0411\\u0443\\u0441\\u0442\\u0435\\u0440"));
    }

    /** A shop that also sells the cloaking CPU. */
    static class CloakShop extends FakeShop {
        @Override
        public Map<String, Offer> offers() {
            return Map.of("equipment_extra_cpu_cl04k-xl", new Offer("equipment_extra_cpu_cl04k-xl", 15_750, true, 1));
        }
    }

    @Test
    void aCloakThePilotHasNoneOfIsBoughtOnceAndNotAgainWhenNoneComes() throws Exception {
        // bought for uridium: the pilot has no CL04K, the item bar no slot for it
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(new BotConfig.BuyRule("equipment_extra_cpu_cl04k-xl", 1, 1)), 0, 0);
        Sim sim = sim(buy, 0, 50_000);
        CloakShop shop = new CloakShop();
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 400_000);
        assertEquals(List.of("equipment_extra_cpu_cl04k-xl x1"), shop.bought, "once; nothing came of it — no more");
    }

    @Test
    void theInvisibilityOfAnyConfigBuysTheShopsCloakWithThePurchasesOff() throws Exception {
        // the config's «Invisibility (CL04K)» with «buy in the shop»: one CL04K-XS when no cloak is there, the purchases
        // themselves off
        BotConfig.Buy off = new BotConfig.Buy(false, List.of(), 0, 0);
        Sim sim = sim(off, 0, 50_000);
        sim.config = sim.config.withModuleSettings("cloak",
                (com.fasterxml.jackson.databind.node.ObjectNode) orbit.config.Json.MAPPER.readTree("{\"on\":true,\"source\":\"buy\"}"));
        FakeShop shop = new FakeShop() {
            @Override
            public Map<String, Offer> offers() {
                return Map.of(CloakSettings.SHOP_CLOAK, new Offer(CloakSettings.SHOP_CLOAK, 475, true, 1));
            }
        };
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        runFor(sim, w, 90_000);
        assertEquals(List.of(CloakSettings.SHOP_CLOAK + " x1"), shop.bought);
        Sim none = sim(off, 0, 50_000);
        none.config = none.config.withModuleSettings("cloak",
                (com.fasterxml.jackson.databind.node.ObjectNode) orbit.config.Json.MAPPER.readTree("{\"on\":true,\"source\":\"none\"}"));
        FakeShop shop2 = new FakeShop();
        BuyWatch w2 = new BuyWatch(none.ctx);
        w2.setShop(shop2);
        runFor(none, w2, 90_000);
        assertEquals(List.of(), shop2.bought, "«only turn it on»: nothing bought");
    }

    @Test
    void theShopsOneShotInvisibilityIsBoughtOnlyVisibleAndOutOfCombat() throws Exception {
        // the shop's CL04K-XS starts at once and adds nothing to the item bar: an accepted purchase is done, no «bought,
        // nothing came»; bought again once the ship is visible, never in combat
        BotConfig.Buy off = new BotConfig.Buy(false, List.of(), 0, 0);
        Sim sim = sim(off, 0, 50_000);
        sim.config = sim.config.withModuleSettings("cloak",
                (com.fasterxml.jackson.databind.node.ObjectNode) orbit.config.Json.MAPPER.readTree("{\"on\":true,\"source\":\"buy\"}"));
        FakeShop shop = new FakeShop() {
            @Override
            public Map<String, Offer> offers() {
                return Map.of(CloakSettings.SHOP_CLOAK, new Offer(CloakSettings.SHOP_CLOAK, 500, true, 1));
            }
        };
        BuyWatch w = new BuyWatch(sim.ctx);
        w.setShop(shop);
        w.fighting(true);
        runFor(sim, w, 90_000);
        assertEquals(List.of(), shop.bought, "in combat: none");
        w.fighting(false);
        runFor(sim, w, 20_000);
        assertEquals(1, shop.bought.size(), "out of combat and visible: one");
        cloak(sim, 1);
        runFor(sim, w, 200_000);
        assertEquals(1, shop.bought.size(), "invisible: none more, no «nothing came» either");
        cloak(sim, 0); // an attack took it off
        runFor(sim, w, 20_000);
        assertEquals(2, shop.bought.size(), "visible again: the next one");
        // never invisible after them: three in a row, then none this run
        runFor(sim, w, 1_200_000);
        assertEquals(4, shop.bought.size());
    }

    private static void cloak(Sim sim, int on) {
        orbit.protocol.gen.LegacyModule inv = new orbit.protocol.gen.LegacyModule();
        inv.message = "0|n|INV|1|" + on;
        sim.world.apply(inv, sim.now);
    }

    @Test
    void aPurchaseThatBroughtNothingIsNotRepeatedAfterARestart(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir)
            throws Exception {
        // live 2026-11-13: the cloak went to the inventory, the restart bought another one
        BotConfig.Buy buy = new BotConfig.Buy(true, List.of(new BotConfig.BuyRule("equipment_extra_cpu_cl04k-xl", 1, 1)), 0, 0);
        Sim sim = sim(buy, 0, 50_000);
        BotContext c = sim.ctx;
        BotContext withDir = new BotContext(c.world(), c.config(), c.actions(), c.nav(), c.traveler(), c.maps(), c.random(),
                c.clock(), c.repair(), c.ship(), dir, c.stats());
        CloakShop shop = new CloakShop();
        BuyWatch first = new BuyWatch(withDir);
        first.setShop(shop);
        runFor(sim, first, 400_000);
        BuyWatch again = new BuyWatch(withDir);
        again.setShop(shop);
        runFor(sim, again, 100_000);
        assertEquals(List.of("equipment_extra_cpu_cl04k-xl x1"), shop.bought, "once, the restart remembers");
    }

    @Test
    void smallLaserPurchasesShotAwayAreNotTakenForNothingCame() {
        // 15 lasers shoot 1 800 rounds in the two minutes of waiting
        assertTrue(BuyWatch.firedWithin("ammunition_laser_lcb-10", 22, 15));
        assertTrue(BuyWatch.firedWithin("ammunition_laser_lcb-10", 1_800, 15));
        assertFalse(BuyWatch.firedWithin("ammunition_laser_lcb-10", 21_000, 15), "a big purchase still has to show");
        assertFalse(BuyWatch.firedWithin("ammunition_laser_lcb-10", 22, 0), "lasers unknown: judged as before");
        assertFalse(BuyWatch.firedWithin("equipment_extra_cpu_cl04k-xl", 1, 15));
    }

    @Test
    void theShopsRefusalIsNoPurchase() {
        // int1, 2026-11-28: the answer to 21 000 LCB-10 mid-fight
        String error = BuyWatch.decoded("eyJpc0Vycm9yIjoxLCAiZXJyb3IiOnsibWVzc2FnZSI6IkVycm9yIn19");
        assertEquals("{\"isError\":1, \"error\":{\"message\":\"Error\"}}", error);
        assertTrue(BuyWatch.refused(error));
        String ok = "{\"result\":\"success\",\"message\":\"\\u0420\\u0430\\u043a\",\"userBalance\":{\"credits\":5}}";
        assertEquals(ok, BuyWatch.decoded(ok), "a plain answer stays as it is");
        assertFalse(BuyWatch.refused(ok));
    }
}
