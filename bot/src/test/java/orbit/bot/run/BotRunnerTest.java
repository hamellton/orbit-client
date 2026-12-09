package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import orbit.config.BotConfig;
import orbit.protocol.gen.KillScreenOptionModule;
import orbit.protocol.gen.KillScreenOptionTypeModule;
import orbit.protocol.gen.KillScreenPostCommand;
import orbit.protocol.gen.PriceModule;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.protocol.gen.UIButtonTriggerRequest;
import orbit.world.maps.MapCatalog;
import org.junit.jupiter.api.Test;

class BotRunnerTest {

    @Test
    void fliesToTheWorkingMapFirst() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 25, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 3_000);
        assertEquals(BotRunner.State.TRAVELLING, r.state());
        assertTrue(r.status().contains("3-6"), r.status());
    }

    static void legacy(Sim sim, String m) {
        orbit.protocol.gen.LegacyModule l = new orbit.protocol.gen.LegacyModule();
        l.message = m;
        sim.world.apply(l, sim.now);
    }

    @Test
    void honorLostForAKillMeansABreakOutOfTheGame() throws Exception {
        // honor lost for a kill means a 15-minute break out of the game
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 25, 10_000, 6_000);
        legacy(sim, "0|LM|ST|HON|0|1000000");
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 1_000);
        legacy(sim, "0|LM|ST|HON|1600|1001600");
        sim.run(r::tick, 1_000);
        assertEquals(0, r.honorBreak(), "honor gained: no break");
        legacy(sim, "0|LM|ST|HON|-12800|988800");
        sim.run(r::tick, 1_000);
        assertEquals(BotConfig.Safety.DEFAULT_HONOR_BREAK_MINUTES, r.honorBreak());
        assertEquals(BotRunner.State.STOPPING, r.state(), "out of the game");
    }

    @Test
    void honorBreakOffGoesOn() throws Exception {
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "PORTAL", 0, 0, 2, 3, null, null, 0, 0));
        Sim sim = new Sim(c, 25, 10_000, 6_000);
        legacy(sim, "0|LM|ST|HON|0|1000000");
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 1_000);
        legacy(sim, "0|LM|ST|HON|-12800|987200");
        sim.run(r::tick, 1_000);
        assertEquals(0, r.honorBreak());
        assertEquals(BotRunner.State.TRAVELLING, r.state());
    }

    @Test
    void doesNothingWhileTheLinkIsLostAndGoesOnAfter() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 25, 10_000, 6_000);
        boolean[] lost = {true};
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setLinkLost(() -> lost[0]);
        sim.run(r::tick, 5_000);
        assertTrue(sim.sent.isEmpty(), sim.sent.toString());
        assertTrue(r.status().contains("No connection"), r.status());
        lost[0] = false;
        sim.run(r::tick, 3_000);
        assertEquals(BotRunner.State.TRAVELLING, r.state());
    }

    @Test
    void goesToRepairAtAPortalWhenHurt() throws Exception {
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "PORTAL", 0, 0));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        orbit.protocol.gen.AttackHitCommand hit = new orbit.protocol.gen.AttackHitCommand();
        hit.attackerId = 99;
        hit.victimId = 1;
        hit.victimHitpoints = 30_000;
        hit.victimShield = 50_000;
        sim.world.apply(hit, sim.now);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 1_000);
        assertEquals(BotRunner.State.REPAIRING, r.state());
        sim.run(r::tick, 60_000);
        var h = sim.hero();
        var portal = MapCatalog.bundled().portals(26).stream()
                .min(java.util.Comparator.comparingDouble(p -> Math.hypot(p.x() - 10_000, p.y() - 6_000))).orElseThrow();
        assertTrue(Math.hypot(h.x() - portal.x(), h.y() - portal.y()) <= Safety.AT_PORTAL, "at the portal: " + h);
    }

    @Test
    void aRushTargetInSightKeepsTheShipFromTheRepair() throws Exception {
        // never leave while the invoke is alive
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "PORTAL", 0, 0));
        java.util.Map<String, BotConfig.NpcRule> npcs = new java.util.HashMap<>(c.npcs());
        npcs.put("\\\\ Invoke XVI //", new BotConfig.NpcRule(600, -10, true, java.util.Set.of("RUSH"),
                java.util.Set.of(), null));
        c = c.withNpcs(npcs);
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        sim.npc(77, "\\\\ Invoke XVI //", 10_600, 6_000);
        orbit.protocol.gen.AttackHitCommand hit = new orbit.protocol.gen.AttackHitCommand();
        hit.attackerId = 99;
        hit.victimId = 1;
        hit.victimHitpoints = 30_000;
        hit.victimShield = 50_000;
        sim.world.apply(hit, sim.now);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        assertTrue(r.state() != BotRunner.State.REPAIRING, "the invoke first: " + r.state());
    }

    @Test
    void takesTheConfiguredFreeRepairAfterAPause() throws Exception {
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "PORTAL", 5, 0));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        KillScreenPostCommand k = new KillScreenPostCommand();
        k.killerName = "someone";
        k.options = List.of(option(KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, 0),
                option(KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR, 0),
                option(KillScreenOptionTypeModule.OPTIONTYPE_AT_DEATHLOCATION_REPAIR, 500));
        sim.world.apply(k, sim.now);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 4_000);
        assertTrue(sim.repairs.isEmpty(), "waits before reviving");
        sim.run(r::tick, 10_000);
        assertEquals(1, sim.repairs.size());
        assertEquals(KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR, sim.repairs.getFirst()[0]);
        assertEquals(3, sim.repairs.getFirst()[1]);
        assertEquals(1, r.deaths());
    }

    @Test
    void theTimeUpWaitsForTheFightToEnd() throws Exception {
        // live 2026-11-13 on 2-7: the time ran out by Boss Kristallon at 70 %, the ship stood to log out and died
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        sim.npc(55, "-=[ Shooter ]=-", 10_400, 6_000);
        orbit.protocol.gen.AttackLaserRunCommand run = new orbit.protocol.gen.AttackLaserRunCommand();
        run.attackerId = 55;
        run.targetId = 1;
        sim.world.apply(run, sim.now);
        r.stopWhenFree("time is up");
        sim.run(r::tick, 3_000);
        assertTrue(r.state() != BotRunner.State.STOPPING, "still fighting: " + r.state());
        orbit.protocol.gen.ShipDestroyedCommand dead = new orbit.protocol.gen.ShipDestroyedCommand();
        dead.destroyedUserId = 55;
        sim.world.apply(dead, sim.now);
        sim.run(r::tick, 500);
        assertEquals(BotRunner.State.STOPPING, r.state());
    }

    @Test
    void stopsAtAPortalAndLogsOut() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        boolean[] out = {false};
        BotRunner r = new BotRunner(sim.ctx, () -> out[0], s -> { });
        sim.run(r::tick, 2_000);
        r.stop("test");
        sim.run(r::tick, 90_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)));
        out[0] = true;
        sim.run(r::tick, 500);
        assertEquals(BotRunner.State.STOPPED, r.state());
    }

    @Test
    void minesBlockingTheWayOutMakeTheLogoutWhereTheShipStands() throws Exception {
        // live 2026-12-09 on 2-3: a field of mines by the way to the base, the ship stood before them for minutes
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        sim.holdShip = true; // the ship gets no nearer the portal
        sim.run(r::tick, 1_000);
        var at = sim.world.snapshot(sim.now).hero();
        for (int i = 0; i < 3; i++) {
            orbit.protocol.gen.AddMineCommand m = new orbit.protocol.gen.AddMineCommand();
            m.hash = "m" + i;
            m.x = (int) at.x() - 300 - i * 200; // between the ship and its way out (the base at 20/20)
            m.y = (int) at.y() - 300;
            sim.world.apply(m, sim.now);
        }
        r.stop("test");
        sim.run(r::tick, 25_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)),
                "under 30 s: still trying to get out to the portal");
        sim.run(r::tick, 15_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)),
                "no nearer for 30 s with mines about: the logout where it stands");
    }

    @Test
    void withoutMinesAShipThatCannotGetOutKeepsFlyingToThePortal() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        sim.holdShip = true;
        r.stop("test");
        sim.run(r::tick, 60_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)),
                "no mines: not in place (the logout stays at a portal or base as required)");
    }

    @Test
    void theInvisibilityOfAnyConfigCloaksTheCollector() throws Exception {
        // a collect config with «Invisibility (CL04K) all the time except in combat»: the cloak on while it collects
        BotConfig c = BotConfig.empty().withModule(BotConfig.Module.COLLECT).withModuleSettings("cloak",
                (com.fasterxml.jackson.databind.node.ObjectNode) orbit.config.Json.MAPPER.readTree("{\"on\":true,\"source\":\"none\"}"));
        Sim sim = new Sim(c, 1, 10_000, 6_000);
        sim.lasers("ammunition_laser_lcb-10", orbit.config.ItemCatalog.CLOAK_BAR);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 5_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.MenuActionRequest a
                && a.menuItemId.equals(orbit.config.ItemCatalog.CLOAK_BAR)), "cloaked");
        Sim off = new Sim(BotConfig.empty().withModule(BotConfig.Module.COLLECT), 1, 10_000, 6_000);
        off.lasers("ammunition_laser_lcb-10", orbit.config.ItemCatalog.CLOAK_BAR);
        BotRunner r2 = new BotRunner(off.ctx, () -> false, s -> { });
        off.run(r2::tick, 5_000);
        assertTrue(off.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.MenuActionRequest a
                && a.menuItemId.equals(orbit.config.ItemCatalog.CLOAK_BAR)), "not set: no cloak");
    }

    @Test
    void givesUpALogoutTheServerKeepsCancelling() throws Exception {
        // live 2026-12-02: an account pressed logout for 6 h after Trinity's window, nobody shooting, the server never ended it
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        r.stop("test");
        sim.run(r::tick, 60_000);
        assertEquals(BotRunner.State.STOPPING, r.state(), "a few presses first");
        sim.run(r::tick, 400_000);
        assertEquals(BotRunner.State.STOPPED, r.state());
        assertEquals(BotRunner.LOGOUT_TRIES,
                sim.sent.stream().filter(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)).count());
    }

    @Test
    void aPlayerShootingTheShipHoldsTheLogoutTillHeStops() throws Exception {
        // on a battle map the server cancels the logout under a player's fire — a common approach logs out
        // only once the escape is over; it used to stand still at the portal pressing it
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        FleeTest.player(sim, 700, "Hunter", "BAD", 1, 10_400, 6_000);
        r.stop("test");
        for (long t = 0; t < 60_000; t += 100) {
            if (t % 1_000 == 0) {
                FleeTest.shoots(sim, 700); // he keeps shooting for a minute
            }
            r.tick();
            sim.now += 100 * Sim.MS;
        }
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)),
                "no logout pressed under his fire");
        orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
        gone.userId = 700;
        sim.world.apply(gone, sim.now);
        sim.run(r::tick, 60_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)),
                "out once nobody shoots");
    }

    @Test
    void logsOutByTheNearestPortalOfAnyFaction() throws Exception {
        // live 2026-11-11 on 5-3: the own faction's portal far left, another faction's close by
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 93, 30_000, 15_000);
        for (int[] g : new int[][] {{1, 2_000, 9_500, 1}, {2, 33_000, 15_500, 0}}) {
            orbit.protocol.gen.JumpgateCreateCommand j = new orbit.protocol.gen.JumpgateCreateCommand();
            j.gateId = g[0];
            j.x = g[1];
            j.y = g[2];
            j.factionId = g[0] == 1 ? 1 : 2;
            j.designId = 1; // plain portals between maps
            j.isVisibleOnMinimap = g[3] == 1;
            sim.world.apply(j, sim.now);
        }
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 500);
        r.stop("test");
        sim.run(r::tick, 20_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 33_000, h.y() - 15_500) <= Safety.AT_PORTAL + 50, "at the near portal: " + h);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId)));
    }

    @Test
    void logsOutNotByAGalaxyGatesPortal() throws Exception {
        // live 2026-11-17 on 3-1: the server's gate portals (company 0, unknown to the map's facts) — the ship went to
        // the one at 17/85 to log out; the real one to 3-2 is at 20/20
        Sim sim = new Sim(CubikonModuleTest.config(9, false), 9, 2_000, 8_000);
        for (int[] g : new int[][] {{1, 1_700, 8_500, 0}, {2, 2_000, 2_000, 3}}) {
            orbit.protocol.gen.JumpgateCreateCommand j = new orbit.protocol.gen.JumpgateCreateCommand();
            j.gateId = g[0];
            j.x = g[1];
            j.y = g[2];
            j.factionId = g[3];
            j.isVisibleOnMinimap = true;
            sim.world.apply(j, sim.now);
        }
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 500);
        r.stop("test");
        sim.run(r::tick, 30_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 2_000, h.y() - 2_000) <= Safety.AT_PORTAL + 50, "at the portal to 3-2: " + h);
    }

    @Test
    void unsupportedModuleStops() {
        Sim sim = new Sim(BotConfig.empty().withModule(BotConfig.Module.UNSUPPORTED), 1, 1_000, 1_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 500);
        assertEquals(BotRunner.State.FAILED, r.state());
    }

    static KillScreenOptionModule option(int type, int price) {
        KillScreenOptionModule o = new KillScreenOptionModule();
        o.repairType = new KillScreenOptionTypeModule();
        o.repairType.repairTypeValue = (short) type;
        o.price = new PriceModule();
        o.price.amount = price;
        o.affordableForPlayer = true;
        return o;
    }

    @SuppressWarnings("unused")
    private static ShipInitializationCommand unused() {
        return null;
    }

    @Test
    void aClickOnTheMapTakesTheShipThereAndTheModuleWaitsAMomentAfter() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        r.order(BotRunner.Order.move(12_000, 9_000));
        sim.run(r::tick, 500);
        assertEquals(BotRunner.State.MANUAL, r.state());
        for (int i = 0; i < 200 && !sim.ctx.nav().idle(); i++) {
            sim.run(r::tick, 100);
        }
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 12_000, h.y() - 9_000) < 150, "there: " + h);
        sim.run(r::tick, (int) BotRunner.HOLD_MS - 500);
        assertEquals(BotRunner.State.MANUAL, r.state(), "the module waits a moment");
        sim.run(r::tick, (int) BotRunner.HOLD_MS + 1_000);
        assertEquals(BotRunner.State.WORKING, r.state(), "the module goes on after the pause");
    }

    @Test
    void theWaitAfterAClickIsTheAccountsSetting() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setClickHold(4_000);
        sim.run(r::tick, 2_000);
        r.order(BotRunner.Order.move(12_000, 9_000));
        sim.run(r::tick, 500);
        for (int i = 0; i < 200 && !sim.ctx.nav().idle(); i++) {
            sim.run(r::tick, 100);
        }
        sim.run(r::tick, 3_000);
        assertEquals(BotRunner.State.MANUAL, r.state(), "4 s set: still waiting after 3");
        sim.run(r::tick, 2_000);
        assertEquals(BotRunner.State.WORKING, r.state(), "and on after it");
    }

    @Test
    void pausedTheShipOnlyFollowsClicks() throws Exception {
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 25, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        r.setPaused(true);
        sim.run(r::tick, 5_000);
        assertEquals(BotRunner.State.PAUSED, r.state(), "does not fly to the working map");
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 10_000, h.y() - 6_000) < 1, "stays: " + h);
        r.order(BotRunner.Order.move(11_000, 6_000));
        sim.run(r::tick, 15_000);
        assertTrue(Math.abs(sim.hero().x() - 11_000) < 150, "went where clicked: " + sim.hero());
        assertEquals(BotRunner.State.PAUSED, r.state(), "and keeps still there");
        r.setPaused(false);
        sim.run(r::tick, 3_000);
        assertEquals(BotRunner.State.TRAVELLING, r.state());
    }

    @Test
    void oneMapAwayIsNotWorthAJumpCpu() throws Exception {
        MapCatalog maps = MapCatalog.bundled();
        int map18 = maps.portals(18).stream().filter(p -> p.toName().equals("1-8")).findFirst().orElseThrow().toId();
        var portal = maps.portals(map18).stream().filter(p -> p.toId() == 18).findFirst().orElseThrow();
        Sim sim = new Sim(CubikonModuleTest.config(90, false), map18, portal.x(), portal.y());
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        assertEquals(1, r.portalHops(18), "1-8 → 1-6: one portal");
        assertTrue(r.portalHops(18) < BotRunner.CPU_FROM_HOPS);
    }

    /** Killed (portal 200, spot 300, base free on offer), revived as the runner picks, alive again; the picked type. */
    private static int dieAndRevive(Sim sim, BotRunner r) {
        KillScreenPostCommand k = new KillScreenPostCommand();
        k.killerName = "camper";
        k.options = List.of(option(KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, 0),
                option(KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR, 200),
                option(KillScreenOptionTypeModule.OPTIONTYPE_AT_DEATHLOCATION_REPAIR, 300));
        sim.world.apply(k, sim.now);
        int before = sim.repairs.size();
        for (int t = 0; t < 300 && sim.repairs.size() == before; t++) {
            sim.run(r::tick, 100);
        }
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 26;
        si.factionId = 3;
        si.x = 10_000;
        si.y = 6_000;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
        sim.run(r::tick, 1_000);
        return sim.repairs.getLast()[0];
    }

    @Test
    void killedAgainAndAgainAfterPaidRevivesTheShipRevivesAtTheBaseOnce() throws Exception {
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 0, "PORTAL", 0, 0, 2, 3));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        int portal = KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR;
        int base = KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR;
        assertEquals(portal, dieAndRevive(sim, r));
        assertEquals(portal, dieAndRevive(sim, r), "killed again a few seconds later: the second paid one");
        assertEquals(base, dieAndRevive(sim, r), "the limit: the base");
        assertEquals(portal, dieAndRevive(sim, r), "the count starts again");
    }

    /** Killed by this one ({@code DestructionTypeModule} cause), revived and alive again. */
    private static void dieBy(Sim sim, BotRunner r, String killer, int cause) {
        KillScreenPostCommand k = new KillScreenPostCommand();
        k.killerName = killer;
        k.cause = new orbit.protocol.gen.DestructionTypeModule();
        k.cause.cause = (short) cause;
        k.options = List.of(option(KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, 0));
        sim.world.apply(k, sim.now);
        sim.run(r::tick, 20_000);
        if (r.state() == BotRunner.State.FAILED) {
            return;
        }
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.mapId = 26;
        si.factionId = 3;
        si.x = 10_000;
        si.y = 6_000;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
        sim.run(r::tick, 1_000);
    }

    @Test
    void oneAndTheSamePlayerKillingTheShipTooOftenStopsTheBot() throws Exception {
        // a common maxDeathsPerPlayer option; NPCs and other players do not count towards it
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 0, "BASE", 0, 0, 0, 3, null, null, 2));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        int player = orbit.protocol.gen.DestructionTypeModule.DESTRUCTIONCAUSE_PLAYER;
        int npc = orbit.protocol.gen.DestructionTypeModule.DESTRUCTIONCAUSE_NPC;
        dieBy(sim, r, "camper", player);
        dieBy(sim, r, "-=[ Invoke XVI ]=-", npc);
        dieBy(sim, r, "-=[ Invoke XVI ]=-", npc);
        dieBy(sim, r, "passer", player);
        assertTrue(r.state() != BotRunner.State.FAILED, "one death from each player: " + r.state());
        dieBy(sim, r, "camper", player);
        assertEquals(BotRunner.State.FAILED, r.state(), "camper twice: the limit");
        assertEquals(5, r.deaths());
    }

    @Test
    void aKillScreenComingAMomentAfterTheDeathStillCountsForItsPlayer() throws Exception {
        // live 2026-11-13: the "ship destroyed (?)" log line, the ship was seen dead before the kill screen came
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 0, "BASE", 0, 0, 0, 3, null, null, 1));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 1_000);
        orbit.protocol.gen.ShipDestroyedCommand dead = new orbit.protocol.gen.ShipDestroyedCommand();
        dead.destroyedUserId = 1;
        sim.world.apply(dead, sim.now);
        sim.run(r::tick, 1_000);
        KillScreenPostCommand k = new KillScreenPostCommand();
        k.killerName = "camper";
        k.cause = new orbit.protocol.gen.DestructionTypeModule();
        k.cause.cause = (short) orbit.protocol.gen.DestructionTypeModule.DESTRUCTIONCAUSE_PLAYER;
        k.options = List.of(option(KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, 0));
        sim.world.apply(k, sim.now);
        sim.run(r::tick, 20_000);
        assertEquals(BotRunner.State.FAILED, r.state(), "one death from camper, the limit is one");
    }

    @Test
    void loggingOutOnABlMapGoesTowardsTheCompanysX8NotBackToTheBlItCameFrom() throws Exception {
        // live 2026-11-13: 1-BL ↔ 2-BL through the nearest portal without end, never logged out — here: just
        // come to 2-BL from 1-BL, by the portal back to it
        var cat = MapCatalog.bundled();
        var back = cat.portals(307).stream().filter(p -> p.toId() == 306).findFirst().orElseThrow();
        var home = orbit.bot.nav.Router.route(cat, 307, back.x(), back.y(), 28, 3, Integer.MAX_VALUE).getFirst();
        assertTrue(home.toId() != 306, "the way to 3-8 does not go back to 1-BL: " + home.toName());
        Sim sim = new Sim(BehemothModuleTest.config(300), 307, back.x(), back.y());
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 2_000);
        r.stopWhenFree("test");
        sim.run(r::tick, 5_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.JumpRequest), "no jump back to 1-BL");
        assertEquals(home.x(), (int) sim.ctx.nav().destination().x(), "to the portal on the way home");
        assertEquals(home.y(), (int) sim.ctx.nav().destination().y());
    }

    @Test
    void livingLongerThanTheWindowAfterAPaidReviveStartsTheCountAgain() throws Exception {
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 0, "PORTAL", 0, 0, 2, 3));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        int portal = KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR;
        assertEquals(portal, dieAndRevive(sim, r));
        assertEquals(portal, dieAndRevive(sim, r));
        sim.now += 4 * 60_000 * Sim.MS; // four quiet minutes
        assertEquals(portal, dieAndRevive(sim, r), "not «in a row» any more");
    }

    @Test
    void thePauseStopsTheShipAndTheEndOfItFliesOnAtOnce() throws Exception {
        // live 2026-11-11: paused, the ship flew on to the module's last click
        Sim sim = new Sim(CubikonModuleTest.config(90, false), 26, 18_000, 11_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 6_000);
        assertTrue(sim.world.snapshot(sim.now).hero().moving(), "flying to a spawn");
        r.setPaused(true);
        sim.run(r::tick, 1_000);
        var at = sim.hero();
        sim.run(r::tick, 2_000);
        assertEquals(at, sim.hero(), "stands still while paused");
        int sent = sim.sent.size();
        r.setPaused(false);
        sim.run(r::tick, 500);
        assertTrue(sim.sent.subList(sent, sim.sent.size()).stream().anyMatch(p -> p instanceof orbit.protocol.gen.MoveRequest),
                "flies on within half a second");
    }

    @Test
    void stoppingWithALowHullFliesStraightOutWithoutRepairing() throws Exception {
        // live 2026-11-11: stopped right after a revive at the portal; the ship repaired first, then left
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "PORTAL", 0, 0));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 1_000);
        orbit.protocol.gen.AttackHitCommand hit = new orbit.protocol.gen.AttackHitCommand();
        hit.attackerId = 99;
        hit.victimId = 1;
        hit.victimHitpoints = 12_000;
        hit.victimShield = 0;
        sim.world.apply(hit, sim.now);
        r.stop("by the button");
        boolean out = false;
        for (int t = 0; t < 900 && !out; t++) {
            sim.run(r::tick, 100);
            out = sim.sent.stream().anyMatch(p -> p instanceof UIButtonTriggerRequest u && "logout".equals(u.itemId));
        }
        assertTrue(out, "logged out with 12% HP, not waiting for the repair");
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.JumpRequest), "no escape jump");
        assertTrue(!r.status().contains("Repair"), r.status());
    }

    @Test
    void aPortalRevivePressedAgainForOneDeathIsOnePaidRevive() throws Exception {
        // live 2026-11-16: the connection lagged, the portal revive went unanswered 15 s and was pressed again;
        // the two presses made the «2 paid in a row» limit and the third press went to the base
        BotConfig c = CubikonModuleTest.config(90, false)
                .withSafety(new BotConfig.Safety(0.5, 0.9, 0.5, 0, null, null, 10, "PORTAL", 5, 0, 2, 60));
        Sim sim = new Sim(c, 26, 10_000, 6_000);
        KillScreenPostCommand k = new KillScreenPostCommand();
        k.killerName = "someone";
        k.options = List.of(option(KillScreenOptionTypeModule.OPTIONTYPE_BASIC_REPAIR, 0),
                option(KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR, 200));
        sim.world.apply(k, sim.now);
        BotRunner r = new BotRunner(sim.ctx, () -> false, s -> { });
        sim.run(r::tick, 50_000); // the server never answers: a press every 15 s
        assertTrue(sim.repairs.size() >= 3, "pressed again: " + sim.repairs.size());
        for (int[] rep : sim.repairs) {
            assertEquals(KillScreenOptionTypeModule.OPTIONTYPE_AT_JUMPGATE_REPAIR, rep[0], "the portal each time");
        }
    }
}
