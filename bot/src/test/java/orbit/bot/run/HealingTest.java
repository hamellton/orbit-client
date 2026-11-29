package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import orbit.config.BotConfig;
import orbit.protocol.gen.AttackHitCommand;
import orbit.protocol.gen.AttackLaserRunCommand;
import orbit.protocol.gen.ShipSelectionCommand;
import orbit.protocol.gen.MenuActionRequest;
import orbit.protocol.gen.MenuCategoryInitializationCommand;
import orbit.protocol.gen.MenuInitializationCommand;
import orbit.protocol.gen.MenuItemInitializationCommand;
import orbit.protocol.gen.MenuItemStatusCommand;
import org.junit.jupiter.api.Test;

class HealingTest {

    static void abilities(Sim sim, String... ids) {
        MenuInitializationCommand menu = new MenuInitializationCommand();
        MenuCategoryInitializationCommand cat = new MenuCategoryInitializationCommand();
        cat.categoryId = "ship_abilities";
        cat.menuItems = java.util.Arrays.stream(ids).map(id -> {
            MenuItemInitializationCommand it = new MenuItemInitializationCommand();
            it.status = new MenuItemStatusCommand();
            it.status.menuItemId = id;
            it.status.available = true;
            it.status.activatable = true;
            return it;
        }).toList();
        menu.categories = List.of(cat);
        sim.world.apply(menu, sim.now);
    }

    static void hurt(Sim sim, double hp, int shield) {
        AttackHitCommand hit = new AttackHitCommand();
        hit.attackerId = 99;
        hit.victimId = 1;
        hit.victimHitpoints = hp;
        hit.victimShield = shield;
        sim.world.apply(hit, sim.now);
    }

    static boolean used(Sim sim, String id) {
        return sim.sent.stream().anyMatch(p -> p instanceof MenuActionRequest m && id.equals(m.menuItemId));
    }

    static void hp(Sim sim, double hp) {
        orbit.protocol.gen.AttributeHitpointUpdateCommand u = new orbit.protocol.gen.AttributeHitpointUpdateCommand();
        u.hitpointsNow = (int) hp;
        u.hitpointsMax = 100_000;
        sim.world.apply(u, sim.now);
    }

    static long clicks(Sim sim, String id) {
        return sim.sent.stream().filter(p -> p instanceof MenuActionRequest m && id.equals(m.menuItemId)).count();
    }

    @Test
    void theRepairRobotIsNotClickedAgainWhileItRepairs() {
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0.2, 0.9, 0.05, 0, null,
                new BotConfig.Heal(0.6, -1, -1), 10, "PORTAL", 0, 0));
        Sim sim = new Sim(c, 1, 5_000, 5_000);
        abilities(sim, Safety.REPAIR_BOT);
        hp(sim, 50_000);
        Safety s = new Safety(sim.ctx);
        double hp = 50_000;
        // out of combat: one click, then a pause while the robot gets going (HP does not move yet)
        for (int t = 0; t < 150; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(1, clicks(sim, Safety.REPAIR_BOT), "one click, the robot needs a moment");
        // the robot works: HP climbs, no more clicks
        for (int t = 0; t < 300; t++) {
            if (t % 10 == 0) {
                hp += 300;
                hp(sim, hp);
            }
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(1, clicks(sim, Safety.REPAIR_BOT), "HP rising: the robot is at work");
        // it stopped short of the threshold: click again
        for (int t = 0; t < 100; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(2, clicks(sim, Safety.REPAIR_BOT));
    }

    @Test
    void aegisHealsHpShieldAndPodInCombat() {
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0.2, 0.9, 0.05, 0, null,
                new BotConfig.Heal(0.6, 0.5, 0.5), 10, "PORTAL", 0, 0));
        Sim sim = new Sim(c, 1, 5_000, 5_000);
        abilities(sim, "ability_aegis_hp-repair", "ability_aegis_shield-repair", "ability_aegis_repair-pod");
        hurt(sim, 40_000, 10_000); // HP 40 %, shield 20 %, attacked
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 120; t++) {
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(used(sim, "ability_aegis_hp-repair"), "HP repair");
        assertTrue(used(sim, "ability_aegis_shield-repair"), "shield repair");
        assertTrue(used(sim, "ability_aegis_repair-pod"), "repair pod");
    }

    @Test
    void solaceHealsAndNothingAboveTheThreshold() {
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0.2, 0.9, 0.05, 0, null,
                new BotConfig.Heal(0.6, -1, -1), 10, "PORTAL", 0, 0));
        Sim sim = new Sim(c, 1, 5_000, 5_000);
        abilities(sim, "ability_solace");
        hurt(sim, 70_000, 50_000);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 50; t++) {
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(!used(sim, "ability_solace"), "HP 70 % is above 60 %");
        hurt(sim, 50_000, 50_000);
        for (int t = 0; t < 50; t++) {
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(used(sim, "ability_solace"));
    }

    @Test
    void aRepairTargetBelowTheStartIsNoTrip() {
        // the palladium profile: go repair below 15 % with no NPC, repair up to 0 % — the reference bot never leaves then
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0, 0, 0.15, 0, null,
                new BotConfig.Heal(0.6, -1, -1), 10, "PORTAL", 0, 0));
        Sim sim = new Sim(c, 1, 5_000, 5_000);
        hp(sim, 10_000);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 50; t++) {
            assertTrue(!s.tick(false), "the module keeps working");
            sim.now += 100 * Sim.MS;
        }
        assertEquals(0, sim.ctx.stats().repairs.get());
        assertTrue(!s.repairing());
    }

    /** Under fire at the portal with little HP: a jump only where a portal leads back. */
    private static boolean jumpsAtPortal(int map, int x, int y) {
        return jumpsAtPortal(map, x, y, BotConfig.Safety.DEFAULT_ESCAPE_HP, false);
    }

    private static boolean jumpsAtPortal(int map, int x, int y, double escapeHp, boolean oneWay) {
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0.3, 0.9, 0.3, 0, null,
                new BotConfig.Heal(-1, -1, -1), 10, "PORTAL", 0, 0).withJumps(escapeHp, oneWay));
        Sim sim = new Sim(c, map, x, y);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 100; t++) {
            hurt(sim, 10_000, 0); // HP 10 %, hit every tick
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        return sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.JumpRequest);
    }

    @Test
    void noEscapeJumpThroughAOneWayPortal() {
        // 5-2 → 5-3: back only by the loop 5-3 → 4-4 → … → 5-1 → 5-2 (live 2026-11-12, a quest on 5-2)
        assertTrue(!jumpsAtPortal(92, 1300, 6750), "5-2 → 5-3 has no way back");
        assertTrue(jumpsAtPortal(2, 2000, 2000), "1-2 → 1-1 and back");
    }

    @Test
    void theEscapeJumpFollowsTheConfig() {
        assertTrue(jumpsAtPortal(92, 1300, 6750, 0.25, true), "the user lets it jump anywhere");
        assertTrue(!jumpsAtPortal(2, 2000, 2000, -1, false), "escape jumps off");
        assertTrue(!jumpsAtPortal(2, 2000, 2000, 0.05, false), "HP 10 % is above 5 %");
    }

    static void base(Sim sim, int id, int type, int faction, int x, int y) {
        orbit.protocol.gen.AssetCreateCommand a = new orbit.protocol.gen.AssetCreateCommand();
        a.assetId = id;
        a.type = new orbit.protocol.gen.AssetTypeModule();
        a.type.typeValue = (short) type;
        a.factionId = faction;
        a.posX = x;
        a.posY = y;
        sim.world.apply(a, sim.now);
    }

    private static Sim lowHp(int map, int x, int y) {
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0.3, 0.9, 0.3, 0, null,
                new BotConfig.Heal(-1, -1, -1), 10, "PORTAL", 0, 0));
        return new Sim(c, map, x, y);
    }

    @Test
    void onFiveTwoTheRepairIsAtTheSharedBaseNotAtAPortal() {
        // on 5-2 the shared station, not a portal
        Sim sim = lowHp(92, 17_500, 6_750); // nearer the 5-1 portal than the station: still the station
        base(sim, 500, 52, 0, 9_900, 6_600); // the shared station's OreTrade (live: 99/66)
        base(sim, 501, 47, 1, 3_000, 6_000);  // another company's: never
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 30; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(9_900, (int) sim.ctx.nav().destination().x());
        assertEquals(6_600, (int) sim.ctx.nav().destination().y());
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.JumpRequest));
    }

    @Test
    void aPortalThatDoesNotLetTheShipThroughIsNotTriedAgain() {
        Sim sim = lowHp(2, 2_000, 2_000); // 1-2 by its 1-1 portal; the jump never happens in the sim
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 300; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        // once is no proof (live 2026-11-13 on the test machine: the first jump right after a revive did not go): the second
        assertEquals(2, sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count());
        assertTrue(sim.ctx.stats().closedPortals.contains("2:2000:2000"));
    }

    @Test
    void onABlacklightMapTheRepairJumpsThroughThePortalWhenShot() {
        // 3-BL's NPCs reach its portals: shot there — through it, whatever the escape threshold
        Sim sim = lowHp(308, 14_027, 3_181); // 3-BL by its 3-8 portal
        hurt(sim, 28_000, 0); // 28 %: below the repair, above the escape-under-fire threshold
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 100; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(1, sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count());
    }

    @Test
    void onABlacklightMapTheRepairStaysAtThePortalWhileNobodyShoots() {
        // the reference bot's SafetyFinder: no fire — no jump, the repair at the portal
        Sim sim = lowHp(308, 19_400, 11_854); // 3-BL by its 2-BL portal
        hp(sim, 28_000);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 200; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.JumpRequest));
    }

    @Test
    void aRepairWhoseHullStopsGrowingEndsAfterAMinute() {
        // live 2026-11-19 on the test machine: daredevil an hour at the 4-2 portal at 59 % of a 60 % target
        Sim sim = lowHp(308, 19_400, 11_854);
        hp(sim, 28_000);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 50; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(s.repairing(), "below the start: off to repair");
        hp(sim, 59_000); // healed to 59 % of a 90 % target, then nothing grows
        for (int t = 0; t < 3_000 && (t < 20 || sim.world.snapshot(sim.now).hero().moving()); t++) {
            s.tick(false); // on the way to the repair place nothing counts
            sim.now += 100 * Sim.MS;
        }
        assertTrue(s.repairing(), "arrived: still repairing");
        for (int t = 0; t < 550; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(s.repairing(), "55 s still: the repair goes on");
        for (int t = 0; t < 100; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(!s.repairing(), "over a minute with nothing growing: the repair ends");
    }

    @Test
    void aRepairStillGrowingIsNotCutShort() {
        Sim sim = lowHp(308, 19_400, 11_854);
        hp(sim, 28_000);
        Safety s = new Safety(sim.ctx);
        double hull = 28_000;
        for (int t = 0; t < 1_500; t++) { // 150 s, a slow repair: +40 a tick
            hull += 40;
            hp(sim, Math.min(hull, 89_000));
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(s.repairing(), "the hull keeps growing: still repairing, 150 s on");
    }

    static void onMap(Sim sim, int map, int x, int y) {
        orbit.protocol.gen.ShipInitializationCommand si = new orbit.protocol.gen.ShipInitializationCommand();
        si.userId = 1;
        si.mapId = map;
        si.factionId = 3;
        si.level = 24; // another company's BL map lets in from 24
        si.x = x;
        si.y = y;
        si.hitPoints = 10_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
    }

    static long jumps(Sim sim) {
        return sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count();
    }

    @Test
    void onABlacklightMapShotItJumpsAndComesStraightBackThenRepairsAtThatPortal() {
        // the reference bot's SafetyFinder (shot: jump through the portal and come back); live 2026-11-19
        // on the test machine (dr strange): 3 hours from BL map to BL map, the repair never done
        Sim sim = lowHp(308, 19_400, 11_854);
        onMap(sim, 308, 19_400, 11_854); // 3-BL by its 2-BL portal
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 30 && jumps(sim) == 0; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(1, jumps(sim), "shot: through the portal");
        onMap(sim, 307, 20_377, 7_996); // 2-BL by its 3-BL portal, nobody shooting
        for (int t = 0; t < 60 && jumps(sim) == 1; t++) {
            s.tick(false);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(2, jumps(sim), "straight back, not on to a third map");
        onMap(sim, 308, 19_400, 11_854); // back on 3-BL by the portal, shot again
        for (int t = 0; t < 200; t++) {
            hurt(sim, 9_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(2, jumps(sim), "back home: the repair at that portal, no more jumps");
    }

    @Test
    void afterAnEscapeJumpTheRepairIsAtThePortalBackNotAtTheBase() {
        // 2-BL → 2-8 under fire (live 2026-11-12): repair by the 2-BL portal and go back, not to 2-8's base
        Sim sim = lowHp(307, 593, 5_884); // 2-BL by its 2-8 portal
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 30; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(1, sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count());
        // the server puts the ship on 2-8, at the portal; then it drifts towards the base
        orbit.protocol.gen.ShipInitializationCommand si = new orbit.protocol.gen.ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 24;
        si.factionId = 3;
        si.level = 24; // another company's 2-BL lets in from 24; an unknown level would keep the ship off it
        si.x = 9_000;
        si.y = 4_000;
        si.speed = 400;
        si.hitPoints = 10_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
        base(sim, 700, 46, 3, 10_500, 2_000);
        for (int t = 0; t < 30; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(11_084, (int) sim.ctx.nav().destination().x(), "to the 2-BL portal, not the base");
        assertEquals(11_084, (int) sim.ctx.nav().destination().y());
        // at that portal: straight back into 2-BL, as the reference bot (the jump left a BL map), the repair at its portal there
        si.x = 11_084;
        si.y = 11_084;
        sim.world.apply(si, sim.now);
        for (int t = 0; t < 100 && jumps(sim) == 1; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(2, jumps(sim), "back into 2-BL");
    }

    @Test
    void aPortalIsNotBlamedWhenTheShipDiedBeforeTheJump() {
        // live 2026-11-13: killed at the 2-8 portal, revived on 2-BL; 8 s on the portal was marked closed
        Sim sim = lowHp(2, 2_000, 2_000);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 30; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertEquals(1, sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count());
        sim.ctx.stats().deaths.incrementAndGet(); // killed before it jumped (the revive counts it)
        for (int t = 0; t < 120; t++) {
            hurt(sim, 60_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(sim.ctx.stats().closedPortals.isEmpty(), "not the portal's fault");
    }

    @Test
    void losingHullFastTheRepairStartsEarlier() {
        // repair below 30 %; losing 4 % a second the ship leaves at about 50 % (6 s of flight)
        Sim sim = lowHp(1, 10_000, 6_000);
        Safety s = new Safety(sim.ctx);
        double hp = 90_000;
        for (int t = 0; t < 200 && !s.repairing(); t++) {
            hp -= 400; // 4 % of 100 000 a second, 10 ticks a second
            hurt(sim, hp, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        assertTrue(s.repairing());
        assertTrue(hp > 45_000, "left at " + hp / 1_000 + " %");
    }

    @Test
    void anotherCompanysBlacklightIsNoShelterBelowLevel24() {
        // 2-BL, level 19 (Sim's ship is VRU — 3-BL is its own; 1-BL and 2-BL are not): by the 1-BL portal, the repair
        // goes to the 2-8 portal, far as it is
        Sim sim = lowHp(307, 9_893, 1_000);
        orbit.protocol.gen.AttributeLevelUpUpdateCommand lv = new orbit.protocol.gen.AttributeLevelUpUpdateCommand();
        lv.level = 19;
        sim.world.apply(lv, sim.now);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 20; t++) {
            hurt(sim, 10_000, 0);
            s.tick(true);
            sim.now += 100 * Sim.MS;
        }
        var d = sim.ctx.nav().destination();
        assertTrue(d.x() == 593 && d.y() == 5_884 || d.x() == 20_377 && d.y() == 7_996,
                "the 2-8 portal or the own (3-BL) one, not 1-BL: " + d.x() + "/" + d.y());
    }

    @Test
    void inAGateTheRepairIsAwayFromTheNpcsNotAtAPortal() {
        // live 2026-11-15 on gb2, GG α: off to the learned portal home at 59 %, shot there, jumped at 21 %, killed
        BotConfig c = BotConfig.empty().withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "BASE", 0, 0));
        Sim sim = new Sim(c, 51, 10_000, 6_500);
        orbit.protocol.gen.JumpgateCreateCommand home = new orbit.protocol.gen.JumpgateCreateCommand();
        home.gateId = 601;
        home.designId = 1;
        home.x = 10_000;
        home.y = 7_000;
        sim.world.apply(home, sim.now);
        sim.npc(70, "-=[ Protegit ]=- α37", 9_500, 6_500);
        sim.npc(71, "-=[ Protegit ]=- α38", 9_600, 6_800);
        orbit.protocol.gen.AttackHitCommand hit = new orbit.protocol.gen.AttackHitCommand();
        hit.attackerId = 70;
        hit.victimId = 1;
        hit.victimHitpoints = 30_000;
        hit.victimShield = 0;
        sim.world.apply(hit, sim.now);
        Safety s = new Safety(sim.ctx);
        sim.run(() -> s.tick(true), 8_000);
        var h = sim.hero();
        assertTrue(h.x() > 11_000, "away from the NPCs on the west: " + h.x() + "/" + h.y());
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.JumpRequest), "no jump out of the gate");
    }

    @Test
    void insideARingOfNpcsTheRepairGoesOutThroughItsGap() {
        // live 2026-11-15 on gb2, GG β: after the kamikaze, inside a ring of Kristallins, the ship tossed about
        java.util.List<double[]> ring = new java.util.ArrayList<>();
        for (int deg = 60; deg <= 300; deg += 30) { // a ring with its gap to the east (−60°…60°)
            double a = Math.toRadians(deg);
            ring.add(new double[] {10_000 + Math.cos(a) * 500, 6_500 + Math.sin(a) * 500});
        }
        double[] to = Safety.gapAway(ring, 10_000, 6_500, orbit.world.maps.MapCatalog.bundled().info(52));
        assertTrue(to[0] > 12_000 && Math.abs(to[1] - 6_500) < 600, "out to the east: " + to[0] + "/" + to[1]);
    }

    /** Ticks a fight: the target loses 1 % a second from 20 %, the hull 0.2 % a second from 32 %; the first tick a repair starts. */
    static long repairAt(BotConfig c) {
        Sim sim = new Sim(c, 1, 5_000, 5_000);
        sim.npc(50, "..::{ Boss Lordakium }::...", 5_300, 5_000);
        AttackLaserRunCommand run = new AttackLaserRunCommand();
        run.attackerId = 1;
        run.targetId = 50;
        sim.world.apply(run, sim.now);
        Safety s = new Safety(sim.ctx);
        for (int t = 0; t < 400; t++) {
            if (t % 10 == 0) {
                ShipSelectionCommand sel = new ShipSelectionCommand();
                sel.userId = 50;
                sel.hitpointsMax = 1_000_000;
                sel.hitpoints = Math.max(0, 200_000 - t / 10 * 10_000);
                sim.world.apply(sel, sim.now);
                hurt(sim, 32_000 - t / 10 * 200, 0);
            }
            if (s.tick(true)) {
                return t / 10;
            }
            sim.now += 100 * Sim.MS;
        }
        return -1;
    }

    @Test
    void aNearlyDeadTargetIsFinishedBeforeTheRepair() throws Exception {
        BotConfig plain = BotConfig.empty().withSafety(new BotConfig.Safety(0.3, 0.9, 0.3, 0, null,
                new BotConfig.Heal(-1, -1, -1), 10, "PORTAL", 0, 0));
        long without = repairAt(plain);
        assertTrue(without >= 3 && without <= 12, "without the setting: off at 30 % of the hull, after ~10 s: " + without);
        BotConfig finish = plain.withModuleSettings("finishFirst",
                orbit.config.Json.MAPPER.readTree("{\"floorHp\": 0.15, \"margin\": 2.0}"));
        long with = repairAt(finish);
        assertTrue(with < 0 || with >= 20, "with it: the target (dead in 20 s) is finished, no repair before: " + with);
        BotConfig low = plain.withModuleSettings("finishFirst",
                orbit.config.Json.MAPPER.readTree("{\"floorHp\": 0.31, \"margin\": 2.0}"));
        long floor = repairAt(low);
        assertTrue(floor >= 3 && floor <= 12, "under the floor: the repair as always: " + floor);
    }
}
