package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.List;
import orbit.bot.mod.GateModule;
import orbit.config.BotConfig;
import orbit.config.Json;
import orbit.protocol.gen.GalaxyGateBuilderGateModule;
import orbit.protocol.gen.GalaxyGateBuilderInfoCommand;
import orbit.protocol.gen.JumpRequest;
import orbit.protocol.gen.JumpgateCreateCommand;
import orbit.protocol.gen.MapAssetActionAvailableCommand;
import orbit.world.WorldSnapshot;
import orbit.world.maps.MapCatalog;
import org.junit.jupiter.api.Test;

/** Galaxy gates modelled on the reference bot and the reference bot: first ABG, then the Zeta, Kappa and Trinity gates. */
class GateModuleTest {

    static BotConfig config(String json) throws Exception {
        ObjectNode s = (ObjectNode) Json.MAPPER.readTree(json);
        BotConfig c = BotConfig.empty();
        c = new BotConfig(c.schema(), "", BotConfig.Module.GALAXY_GATE, c.general(), c.npcs(), c.loot(), c.collect(),
                c.pet(), c.safety(), c.zones(), c.safetySpots(), c.modules(), c.extra(), c.buy(), c.session(), c.flee(),
                c.group());
        return c.withModuleSettings(BotConfig.Module.GALAXY_GATE.key(), s);
    }

    static int home() {
        return MapCatalog.bundled().byName("3-1").id();
    }

    /** The builder's answer: each {id, parts, lives}. */
    static void info(Sim sim, double energy, int[]... gates) {
        sim.now = Math.max(sim.now, 1_000 * Sim.MS); // the game's clock is never 0
        GalaxyGateBuilderInfoCommand c = new GalaxyGateBuilderInfoCommand();
        c.money = 300_000;
        c.samples = energy;
        c.energy_cost = 100;
        c.spinamount_selected = 1;
        List<GalaxyGateBuilderGateModule> list = new ArrayList<>();
        for (int[] g : gates) {
            GalaxyGateBuilderGateModule m = new GalaxyGateBuilderGateModule();
            m.id = (byte) g[0];
            m.currPart = (short) g[1];
            m.livesLeft = g[2];
            m.lifePrice = g[2] > 0 ? 10_000 : -1;
            m.mode = switch (g[0]) {
                case 1 -> "alpha";
                case 2 -> "beta";
                case 3 -> "gamma";
                default -> "gate" + g[0];
            };
            list.add(m);
        }
        c.gates = list;
        sim.world.apply(c, sim.now);
    }

    /** Trinity's portal (type 304) at (x, y), as on 2-1 of ru1. */
    static void trinityPortal(Sim sim, int x, int y) {
        portal(sim, 783, 304, x, y);
    }

    static void portal(Sim sim, int id, int design, int x, int y) {
        JumpgateCreateCommand p = new JumpgateCreateCommand();
        p.gateId = id;
        p.designId = design;
        p.x = x;
        p.y = y;
        sim.world.apply(p, sim.now);
    }

    /** Ticks the module, offering a portal's jump once the ship is close (as the server). */
    static void run(Sim sim, GateModule m, long ms) {
        for (long t = 0; t < ms; t += 100) {
            m.tick();
            var w = sim.world.snapshot(sim.now);
            for (var p : w.portals().values()) {
                boolean near = Math.hypot(p.x() - w.hero().x(), p.y() - w.hero().y()) < 500;
                if (near != w.activatable().containsKey(p.id())) {
                    MapAssetActionAvailableCommand a = new MapAssetActionAvailableCommand();
                    a.mapAssetId = p.id();
                    a.activatable = near;
                    sim.world.apply(a, sim.now);
                }
            }
            sim.now += 100 * Sim.MS;
        }
    }

    @Test
    void trinityAloneIsAskedForOnX1UnlessX8IsSet() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"trinity\"]}"), home(), 10_000, 6_000);
        assertEquals(home(), new GateModule(sim.ctx).workingMap(), "the client by hand at the base of 2-1");
        Sim eight = new Sim(config("{\"gates\":[\"trinity\"],\"trinityMap\":8}"), home(), 10_000, 6_000);
        assertEquals(MapCatalog.bundled().byName("3-8").id(), new GateModule(eight.ctx).workingMap(), "AstraBot's X-8");
        Sim both = new Sim(config("{\"gates\":[\"alpha\",\"trinity\"]}"), home(), 10_000, 6_000);
        assertEquals(home(), new GateModule(both.ctx).workingMap(), "with portal gates: their x-1");
    }

    @Test
    void trinityTakesTheArenaOpenTodayAndItsOwnFreeEntry() {
        // ru1 2026-11-28 (a Saturday): Genome open and free, isFree false, no keys
        var t = new orbit.world.WorldSnapshot.Trinity(0, java.util.List.<String[]>of(new String[] {"2", "1"}), 1,
                "resource_collectable_trinity-token", 0, false, 1);
        assertEquals(2, GateModule.trinityArena(t, 1), "Hellfire wanted, Genome open");
        assertEquals(2, GateModule.trinityArena(t, 2));
        assertTrue(GateModule.trinityFree(t, 2));
        assertFalse(GateModule.trinityFree(t, 1));
        var used = new orbit.world.WorldSnapshot.Trinity(0, java.util.List.<String[]>of(new String[] {"1", "0"}), 5, "", 0,
                false, 1);
        assertFalse(GateModule.trinityFree(used, 1), "GE3 2026-11-12: the free entry used");
        assertEquals(0, GateModule.trinityArena(orbit.world.WorldSnapshot.Trinity.NONE, 1), "none open");
    }

    @Test
    void trinitysWindowComesForAJumpAwayFromPortalsAndTheOpenArenaIsEntered() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"trinity\"],\"trinityAttribute\":1,\"trinityUpgrade\":false,\"trinitySkip\":false}"), home(), 10_000, 6_000);
        info(sim, 0);
        trinityPortal(sim, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 3_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.JumpRequest), "a jump asks for the window");
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.TrinityTrialsUIRequest),
                "its own request is never answered");
        orbit.protocol.gen.TrinityTrialsGateWindowCommand c = new orbit.protocol.gen.TrinityTrialsGateWindowCommand();
        c.lootId = "resource_collectable_trinity-token";
        orbit.protocol.gen.TupleTwoModule genome = new orbit.protocol.gen.TupleTwoModule();
        genome.param0 = "2";
        genome.param1 = "1";
        c.openAttributes = new ArrayList<>(List.of(genome));
        c.openDifficulty = 1;
        sim.world.apply(c, sim.now);
        run(sim, m, 1_000);
        var enter = sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.TrinityTrialsGateEnterRequest)
                .map(p -> (orbit.protocol.gen.TrinityTrialsGateEnterRequest) p).findFirst().orElseThrow();
        assertEquals(2, enter.attributeType, "Genome, the arena open today");
        assertEquals(1, enter.difficulty);
    }

    @Test
    void theHighestOpenDifficultyIsTakenWhenAskedFor() {
        assertEquals(3, GateModule.trinityDifficulty(0, 3), "0: what the OS module opened");
        assertEquals(1, GateModule.trinityDifficulty(0, 0), "nothing said: the first");
        assertEquals(2, GateModule.trinityDifficulty(2, 3));
        assertEquals(3, GateModule.trinityDifficulty(5, 3), "never above the open one");
        assertEquals(5, GateModule.trinityDifficulty(0, 7));
    }

    @Test
    void onSundayTheArenaStillFreeIsTakenAndAUsedDayWaitsForServerMidnight() throws Exception {
        var sunday = new orbit.world.WorldSnapshot.Trinity(0,
                java.util.List.<String[]>of(new String[] {"1", "0"}, new String[] {"2", "1"}), 1, "", 0, false, 1);
        assertEquals(2, GateModule.trinityArena(sunday, 1), "Hellfire used, Genome still free");
        long berlin2330 = java.time.ZonedDateTime.of(2026, 11, 28, 23, 30, 0, 0, java.time.ZoneId.of("Europe/Berlin"))
                .toInstant().toEpochMilli();
        assertEquals(30 * 60_000L, GateModule.msToServerMidnight(berlin2330));

        Sim sim = new Sim(config("{\"gates\":[\"trinity\"]}"), home(), 10_000, 6_000);
        info(sim, 0);
        trinityPortal(sim, 10_300, 6_000);
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 1_000);
        orbit.protocol.gen.TrinityTrialsGateWindowCommand c = new orbit.protocol.gen.TrinityTrialsGateWindowCommand();
        c.lootId = "resource_collectable_trinity-token";
        orbit.protocol.gen.TupleTwoModule used = new orbit.protocol.gen.TupleTwoModule();
        used.param0 = "2";
        used.param1 = "0";
        c.openAttributes = new ArrayList<>(List.of(used));
        c.openDifficulty = 1;
        sim.world.apply(c, sim.now);
        run(sim, m, 1_000);
        long jumps = sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count();
        run(sim, m, 10 * 60_000);
        assertEquals(jumps, sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.JumpRequest).count(),
                "no more jumps for the window till the reset");
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.TrinityTrialsGateEnterRequest));
    }

    @Test
    void trinityIsEnteredByItsOwnPortalNotByAJumpElsewhere() throws Exception {
        // Oracle 2026-11-28: jumps at the base and out of another portal got no window; the client by hand jumped at
        // portal 304 of 2-1 and had it
        Sim sim = new Sim(config("{\"gates\":[\"trinity\"]}"), home(), 2_000, 2_000);
        info(sim, 0);
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 3_000);
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "the map's portals not known: no jump");
        portal(sim, 1, 1, 2_000, 2_000); // the portal it came out of
        trinityPortal(sim, 10_700, 3_000);
        run(sim, m, 60_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "at Trinity's portal: the jump");
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 10_700, h.y() - 3_000) < 500, "at portal 304: " + h.x() + "/" + h.y());
    }

    @Test
    void noTrinityPortalOnTheMapSkipsIt() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"trinity\"]}"), home(), 10_000, 6_000);
        info(sim, 0);
        portal(sim, 1, 1, 2_000, 2_000);
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 20_000);
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "no event: no jump at all");
    }

    @Test
    void aPlacedGateIsEnteredByItsPortalOnX1() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\",\"beta\"]}"), home(), 10_000, 6_000);
        info(sim, 0, new int[] {1, 5, -1}, new int[] {2, 0, 3});
        portal(sim, 500, 2, 9_000, 6_000); // α's portal: α is not placed, β is
        portal(sim, 501, 3, 11_500, 6_000);
        GateModule m = new GateModule(sim.ctx);
        assertEquals(home(), m.workingMap());
        run(sim, m, 20_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "jumped");
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 11_500, h.y() - 6_000) < 500, "at β's portal: " + h.x() + "/" + h.y());
    }

    @Test
    void allPartsThereThePlaceIsAskedFor() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"]}"), home(), 10_000, 6_000);
        info(sim, 0, new int[] {1, 34, -1});
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 2_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderSetupGateRequest r
                && r.gateId == 1), "«prepare jump» for α");
    }

    @Test
    void theAnswerToAnEarlierPlacementDoesNotStopTheNextOne() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"]}"), home(), 10_000, 6_000);
        sim.now = 1_000 * Sim.MS;
        orbit.protocol.gen.GalaxyGateBuilderSetupGateCommand old = new orbit.protocol.gen.GalaxyGateBuilderSetupGateCommand();
        old.id = 1; // α placed an hour ago, run and done since
        sim.world.apply(old, sim.now);
        sim.now += 3_600_000 * Sim.MS;
        info(sim, 0, new int[] {1, 34, -1});
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 2_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderSetupGateRequest r
                && r.gateId == 1), "«prepare jump» for α again");
    }

    @Test
    void partsMissingItSpinsWithTheFreeEnergyOnly() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"],\"build\":true}"), home(), 10_000, 6_000);
        info(sim, 50, new int[] {1, 5, -1});
        GateModule m = new GateModule(sim.ctx);
        for (int i = 0; i < 50; i++) {
            int before = sim.sent.size();
            run(sim, m, 100);
            if (sim.sent.subList(before, sim.sent.size()).stream()
                    .anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest)) {
                orbit.protocol.gen.GalaxyGateBuilderMultiEnergyCommand a = new orbit.protocol.gen.GalaxyGateBuilderMultiEnergyCommand();
                a.gateMode = "alpha";
                a.samples = 49;
                a.money = 300_000;
                a.spinamount_selected = 1;
                a.gatePartIds = new ArrayList<>(List.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6));
                sim.world.apply(a, sim.now);
            }
        }
        assertEquals(6, sim.world.snapshot(sim.now).gates().gate(1).parts(), "the parts by the spin's answer");
        long spins = sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest r
                && r.gateId == 1).count();
        assertTrue(spins >= 3, "spins: " + spins);
        Sim poor = new Sim(config("{\"gates\":[\"alpha\"],\"build\":true}"), home(), 10_000, 6_000);
        info(poor, 0, new int[] {1, 5, -1});
        GateModule m2 = new GateModule(poor.ctx);
        run(poor, m2, 5_000);
        assertTrue(poor.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest),
                "no energy, uridium kept");
    }

    @Test
    void inTheGateItsNpcsAreFoughtWithoutAConfigRule() throws Exception {
        int alpha = MapCatalog.bundled().byName("GG α") != null ? MapCatalog.bundled().byName("GG α").id() : 51;
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"]}"), alpha, 10_000, 6_500);
        sim.lasers("ammunition_laser_lcb-10");
        sim.npc(900, "-=[ Streuner ]=- α1", 10_600, 6_500);
        GateModule m = new GateModule(sim.ctx);
        assertEquals(alpha, m.workingMap(), "in a gate: no travel");
        run(sim, m, 3_000);
        assertEquals(900, m.fightTarget());
    }

    @Test
    void theGateCompletedItGoesHomeByThePortal() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"]}"), 51, 10_000, 6_500);
        info(sim, 0, new int[] {1, 0, 2});
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 1_000);
        portal(sim, 600, 2, 12_000, 6_500); // a stage portal is not taken once the gate is done
        portal(sim, 601, 1, 8_000, 6_500);
        orbit.protocol.gen.GalaxyGateBuilderGateCompleteCommand done = new orbit.protocol.gen.GalaxyGateBuilderGateCompleteCommand();
        done.gateId = 1;
        sim.world.apply(done, sim.now);
        run(sim, m, 20_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 8_000, h.y() - 6_500) < 500, "at the home portal: " + h.x() + "/" + h.y());
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest));
    }

    @Test
    void betweenStagesTheGatesPortalIsTaken() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"]}"), 51, 10_000, 6_500);
        info(sim, 0, new int[] {1, 0, 3});
        GateModule m = new GateModule(sim.ctx);
        portal(sim, 600, 2, 12_000, 6_500);
        portal(sim, 601, 1, 8_000, 6_500);
        run(sim, m, 20_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 12_000, h.y() - 6_500) < 500, "the stage portal, not home: " + h.x() + "/" + h.y());
        assertFalse(Math.hypot(h.x() - 8_000, h.y() - 6_500) < 500);
    }

    @Test
    void inTheGateAstraBotsFormationsTheFightsModeAndVeteranOnTheLastStage() throws Exception {
        // as the reference bot: Wheel on Streuner, Lordakia, Saimon, Drill on Kristallin; at the gate's end configuration 2 and
        // Veteran
        BotConfig base = config("""
                {"gates":["alpha"],"useEndGateConfig":true,"endGateConfig":2,"endGateFormation":"drone_formation_f-3d-vt",
                 "npcFormations":{"streuner":"drone_formation_f-3d-wl","kristallin":"drone_formation_f-3d-dr"}}""");
        BotConfig.General g = base.general();
        base = base.withGeneral(new BotConfig.General(g.workingMap(), new BotConfig.ShipMode(1, "drone_formation_f-3d-dr"),
                new BotConfig.ShipMode(1, "drone_formation_f-3d-dr"), new BotConfig.ShipMode(2, "drone_formation_f-3d-rg"),
                false, false, 0, false, false, true, true));
        Sim sim = new Sim(base, 51, 10_000, 6_500);
        info(sim, 0, new int[] {1, 0, 5});
        sim.npc(900, "-=[ Streuner ]=- α1", 12_000, 6_500);
        GateModule m = new GateModule(sim.ctx);
        BotConfig c = m.config();
        assertEquals("drone_formation_f-3d-wl", c.npc("-=[ Streuner ]=- α1").formation());
        assertFalse(c.general().runModeTravel(), "flown to in the fight's mode");
        assertFalse(c.general().runModeChase());
        assertEquals(1, c.general().offensive().config());
        orbit.protocol.gen.GalaxyGateBuilderGateWaveUpdateCommand wave = new orbit.protocol.gen.GalaxyGateBuilderGateWaveUpdateCommand();
        wave.gateId = 1;
        wave.currWave = 37;
        sim.world.apply(wave, sim.now);
        c = m.config();
        assertEquals(new BotConfig.ShipMode(2, "drone_formation_f-3d-vt"), c.general().offensive(), "the last stage");
        assertEquals(null, c.npc("-=[ Streuner ]=- α1").formation(), "the end's formation wins");
    }

    @Test
    void theSpinsGoToTheGateNearestItsPartsNotTheFirstOfTheList() throws Exception {
        // live 2026-11-15 on gb2: α done, α spun from 0/34 while β had 47/48
        Sim sim = new Sim(config("{\"gates\":[\"alpha\",\"beta\",\"gamma\"],\"build\":true}"), home(), 10_000, 6_000);
        info(sim, 50, new int[] {1, 0, -1}, new int[] {2, 47, -1}, new int[] {3, 6, -1});
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 2_000);
        var spins = sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest)
                .map(p -> (int) ((orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest) p).gateId).toList();
        assertFalse(spins.isEmpty());
        assertTrue(spins.stream().allMatch(id -> id == 2), "β: " + spins);
    }

    @Test
    void withBuildInGateItSpinsForTheNextGateWhilePassingOne() throws Exception {
        // user's choice 2026-12-05: in α (placed, run now) the builder spins for β, as the reference bot and the reference plugin do
        String on = "{\"gates\":[\"alpha\",\"beta\"],\"build\":true,\"buildInGate\":true}";
        Sim sim = new Sim(config(on), 51, 10_000, 6_500);
        info(sim, 50, new int[] {1, 0, 3}, new int[] {2, 20, -1});
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 3_000);
        var spins = sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest)
                .map(p -> (int) ((orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest) p).gateId).toList();
        assertFalse(spins.isEmpty(), "spins in the gate");
        assertTrue(spins.stream().allMatch(id -> id == 2), "for β: " + spins);

        Sim off = new Sim(config("{\"gates\":[\"alpha\",\"beta\"],\"build\":true}"), 51, 10_000, 6_500);
        info(off, 50, new int[] {1, 34, 3}, new int[] {2, 20, -1});
        run(off, new GateModule(off.ctx), 3_000);
        assertFalse(off.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest),
                "off by default: no spins in a gate");

        Sim ready = new Sim(config(on), 51, 10_000, 6_500);
        info(ready, 50, new int[] {1, 34, 3}, new int[] {2, 48, -1}, new int[] {3, 2, -1});
        run(ready, new GateModule(ready.ctx), 3_000);
        assertFalse(ready.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest),
                "β has all its parts: the next run is ready, no spins (as at the base)");

        // live 2026-12-05 on gb2: in α (placed, run now) a second α was built and the spins went on — with one builder
        // for the three, the parts that fell to the full α were lost
        Sim again = new Sim(config(on), 51, 10_000, 6_500);
        info(again, 50, new int[] {1, 34, 3}, new int[] {2, 20, -1});
        run(again, new GateModule(again.ctx), 3_000);
        assertFalse(again.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest),
                "the gate the ship is in has a full set again: the next run is ready, no spins");
    }

    static void kristallins(Sim sim, int cx, int cy, int spread) {
        for (int i = 0; i < 5; i++) {
            sim.npc(800 + i, "-=[ Kristallin ]=- α2" + (i % 4 + 1), cx + (i - 2) * spread, cy);
            orbit.protocol.gen.AttackLaserRunCommand shot = new orbit.protocol.gen.AttackLaserRunCommand();
            shot.attackerId = 800 + i;
            shot.targetId = 1;
            sim.world.apply(shot, sim.now);
        }
    }

    static void petHp(Sim sim, int hp, int max) {
        orbit.protocol.gen.PetHitpointsUpdateCommand u = new orbit.protocol.gen.PetHitpointsUpdateCommand();
        u.hitpointsNow = hp;
        u.hitpointsMax = max;
        sim.world.apply(u, sim.now);
    }

    @Test
    void kamikazeAsDarkBotGathersTheFlaggedOnesThenStopsAndBlowsWhenTheyAreTight() throws Exception {
        // kamikaze and the ship's behaviour exactly as the reference bot (the reference plugin KamikazeHandler)
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"],\"kamikaze\":{\"enabled\":true,\"minNpcs\":5}}")
                .withPet(new BotConfig.Pet(true, "GUARD")), 51, 8_500, 6_200);
        PetCareTest.owned(sim);
        PetCareTest.launched(sim);
        petHp(sim, 1_000, 10_000); // under 19 %: the pet can blow
        GateModule m = new GateModule(sim.ctx);
        kristallins(sim, 8_500, 5_000, 250); // spread 1 000: not tight yet
        run(sim, m, 300);
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_PASSIVE, m.petGear(), "gathering: the pet passive");
        assertEquals(0, m.fightTarget(), "no shooting at them");
        assertTrue(m.status().contains("kamikaze"), m.status());
        for (int i = 0; i < 5; i++) {
            orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
            gone.userId = 800 + i;
            sim.world.apply(gone, sim.now);
        }
        kristallins(sim, 8_500, 5_000, 50); // spread 200: tight
        run(sim, m, 300);
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_KAMIKAZE, m.petGear(), "tight and full hull: the blast");
        // the nearest one locked (selected) as the reference bot does before the gear, never shot at
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest r && r.targetId >= 800
                && r.targetId < 805), "one of them locked");
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.AttackLaserRequest), "no shooting");
    }

    @Test
    void aloneTheShipBringsItsPetUnderNineteenPercentWithRocketsFirst() throws Exception {
        // the reference plugin petReadyForKamikaze: no group and the pet at full HP — lock the own pet and launch rockets at it
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"],\"kamikaze\":{\"enabled\":true,\"minNpcs\":5}}")
                .withPet(new BotConfig.Pet(true, "GUARD")), 51, 8_500, 6_200);
        PetCareTest.owned(sim);
        PetCareTest.launched(sim);
        petHp(sim, 10_000, 10_000);
        GateModule m = new GateModule(sim.ctx);
        kristallins(sim, 8_500, 5_000, 50); // tight already
        run(sim, m, 2_000);
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_PASSIVE, m.petGear(), "the pet too healthy to blow");
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.AttackRocketRequest r && r.targetId == 500),
                "rockets at the own pet");
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest r && r.targetId >= 800
                && r.targetId < 805), "no NPC locked before all is ready");
        petHp(sim, 1_500, 10_000);
        run(sim, m, 300);
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_KAMIKAZE, m.petGear(), "under 19 %: the blast");
    }

    @Test
    void flaggedOnesFlyingAtTheShipCountFromTheStartAsDarkBotsIsAiming() throws Exception {
        // live 2026-11-15 on gb2, GG β: Sibelonits coming at the ship, not shooting yet — fought by lasers; the reference bot's
        // isAiming is the way the NPC faces, so it gathers them from the wave's start
        Sim sim = new Sim(config("{\"gates\":[\"beta\"],\"kamikaze\":{\"enabled\":true,\"minNpcs\":5}}")
                .withPet(new BotConfig.Pet(true, "GUARD")), 52, 9_500, 5_500);
        sim.lasers("ammunition_laser_lcb-10");
        PetCareTest.owned(sim);
        PetCareTest.launched(sim);
        GateModule m = new GateModule(sim.ctx);
        for (int i = 0; i < 6; i++) {
            sim.npc(800 + i, "-=[ Sibelonit ]=- β2" + (9 + i % 4), 7_000 + i * 300, 3_000);
            orbit.protocol.gen.MoveCommand mv = new orbit.protocol.gen.MoveCommand();
            mv.userId = 800 + i;
            mv.x = 9_500;
            mv.y = 5_500;
            mv.timeToTarget = 60_000;
            sim.world.apply(mv, sim.now);
        }
        run(sim, m, 1_000);
        assertEquals(0, m.fightTarget(), "not shot: gathered");
        assertTrue(m.status().contains("kamikaze"), m.status());
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.AttackLaserRequest));
    }

    @Test
    void flaggedOnesNotAimingAreFoughtAsUsualAsInDarkBot() throws Exception {
        // the reference plugin counts only the ones aiming at the ship; no "wave of flagged ones" guess
        Sim sim = new Sim(config("{\"gates\":[\"beta\"],\"kamikaze\":{\"enabled\":true,\"minNpcs\":5}}")
                .withPet(new BotConfig.Pet(true, "GUARD")), 52, 17_000, 11_000);
        sim.lasers("ammunition_laser_lcb-10");
        PetCareTest.owned(sim);
        PetCareTest.launched(sim);
        GateModule m = new GateModule(sim.ctx);
        for (int i = 0; i < 5; i++) {
            sim.npc(800 + i, "-=[ Kristallin ]=- β2" + (i % 4 + 1), 18_000 + i * 200, 12_000);
        }
        run(sim, m, 3_000);
        assertTrue(m.fightTarget() >= 800 && m.fightTarget() < 805, "fought: " + m.fightTarget());
    }

    @Test
    void betweenWavesTheShipWaitsByTheCentreAsSharedPluginInTheRunMode() throws Exception {
        // the reference plugin moveToCenter: (centre − 500, centre − 500), within 250; useRunConfig
        Sim sim = new Sim(config("{\"gates\":[\"beta\"]}"), 52, 13_000, 8_000);
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 30_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 9_500, h.y() - 5_500) <= 260, h.x() + "/" + h.y() + " " + m.status());
        assertTrue(m.status().contains("waiting for the wave"), m.status());
    }

    @Test
    void aFarNearlyDeadTargetIsLeftForAHealthyOneNearerTheCentre() throws Exception {
        // the reference plugin skipFarTarget
        WorldSnapshot.Hero h = new Sim(config("{}"), 52, 14_000, 6_000).world.snapshot(0).hero();
        double[] c = {10_000, 6_000};
        orbit.world.World world = new orbit.world.World();
        WorldSnapshot.Ship far = ship(world, 1, 15_500, 8_000, 20);
        WorldSnapshot.Ship near = ship(world, 2, 12_000, 7_000, 90);
        assertTrue(GateModule.skipFar(far, java.util.List.of(far, near), h, c));
        WorldSnapshot.Ship healthy = ship(world, 1, 15_500, 8_000, 80);
        assertFalse(GateModule.skipFar(healthy, java.util.List.of(healthy, near), h, c), "over 25 %: kept");
    }

    static WorldSnapshot.Ship ship(orbit.world.World world, int id, int x, int y, int hpPercent) {
        orbit.protocol.gen.ShipCreateCommand cr = new orbit.protocol.gen.ShipCreateCommand();
        cr.userId = id;
        cr.npc = true;
        cr.userName = "-=[ Sibelon ]=- β25";
        cr.x = x;
        cr.y = y;
        world.apply(cr, 0);
        orbit.protocol.gen.ShipSelectionCommand sel = new orbit.protocol.gen.ShipSelectionCommand();
        sel.userId = id;
        sel.hitpoints = hpPercent * 1_000;
        sel.hitpointsMax = 100_000;
        world.apply(sel, 0);
        return world.snapshot(0).ships().get(id);
    }

    @Test
    void aTargetBeyondTheFieldsCornerIsShotFromTheCornerAsDarkBot() throws Exception {
        // live 2026-11-15 on gb2, GG β: Sibelonits at 210/135, past the 21 000 × 13 100 field — the reference bot's
        // searchValidLocation (+0.3 rad, +2) finds the corner, within the laser's reach
        Sim sim = new Sim(config("{\"gates\":[\"beta\"]}"), 52, 19_000, 11_500);
        sim.lasers("ammunition_laser_lcb-10");
        GateModule m = new GateModule(sim.ctx);
        sim.npc(900, "-=[ Sibelonit ]=- β29", 21_000, 13_500);
        run(sim, m, 20_000);
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 21_000, h.y() - 13_500) <= 500, h.x() + "/" + h.y());
    }

    @Test
    void fewerThanFiveFlaggedOnesTheFightGoesOnAsUsual() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"],\"kamikaze\":{\"enabled\":true,\"minNpcs\":5}}")
                .withPet(new BotConfig.Pet(true, "GUARD")), 51, 8_500, 6_200);
        sim.lasers("ammunition_laser_lcb-10");
        PetCareTest.owned(sim);
        PetCareTest.launched(sim);
        GateModule m = new GateModule(sim.ctx);
        sim.npc(900, "-=[ Kristallin ]=- α21", 8_700, 6_200);
        run(sim, m, 2_000);
        assertEquals(900, m.fightTarget());
    }

    private static int counted(Sim sim, String what) {
        return sim.ctx.stats().gates().entrySet().stream().filter(e -> e.getKey().endsWith("|" + what))
                .mapToInt(java.util.Map.Entry::getValue).sum();
    }

    @Test
    void theSpinsExtraEnergyAndUridiumAreCountedByTheBuildersAnswers() throws Exception {
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"],\"build\":true,\"energyOnly\":false,\"minUridium\":0}"),
                home(), 10_000, 6_000);
        info(sim, 2, new int[] {1, 5, -1});
        GateModule m = new GateModule(sim.ctx);
        double[] left = {2, 300_000};
        int answers = 0;
        for (int i = 0; i < 60 && answers < 4; i++) {
            int before = sim.sent.size();
            run(sim, m, 100);
            if (sim.sent.subList(before, sim.sent.size()).stream()
                    .anyMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderMultiEnergyRequest)) {
                // two spins on the extra energy, then each for 100 uridium; 5 000 more gone elsewhere meanwhile
                if (left[0] > 0) {
                    left[0]--;
                } else {
                    left[1] -= 100 + (answers == 3 ? 5_000 : 0);
                }
                orbit.protocol.gen.GalaxyGateBuilderMultiEnergyCommand a = new orbit.protocol.gen.GalaxyGateBuilderMultiEnergyCommand();
                a.gateMode = "alpha";
                a.samples = left[0];
                a.money = left[1];
                a.spinamount_selected = 1;
                a.gatePartIds = new ArrayList<>(List.of((short) 1, (short) 2, (short) 3, (short) 4, (short) 5, (short) 6));
                sim.world.apply(a, sim.now);
                answers++;
            }
        }
        run(sim, m, 1_000);
        assertEquals(4, answers);
        assertEquals(2, counted(sim, "energy"));
        assertEquals(200, counted(sim, "uridium"), "no more than a spin's price each");
    }

    @Test
    void twoLivesLeftOneMoreIsBoughtWhileTheUridiumLasts() throws Exception {
        // two lives left: one more is bought for uridium while there is enough
        Sim sim = new Sim(config("{\"gates\":[\"alpha\"],\"buyLives\":true}"), home(), 10_000, 6_000);
        info(sim, 0, new int[] {1, 0, 2});
        GateModule m = new GateModule(sim.ctx);
        run(sim, m, 1_000);
        assertEquals(1, sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderBuyLifeRequest r
                && r.gateId == 1).count());
        assertEquals(10_000, counted(sim, "uridium"), "the life's price");
        Sim enough = new Sim(config("{\"gates\":[\"alpha\"],\"buyLives\":true}"), home(), 10_000, 6_000);
        info(enough, 0, new int[] {1, 0, 3});
        run(enough, new GateModule(enough.ctx), 1_000);
        assertTrue(enough.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderBuyLifeRequest),
                "three: in stock");
        Sim off = new Sim(config("{\"gates\":[\"alpha\"]}"), home(), 10_000, 6_000);
        info(off, 0, new int[] {1, 0, 1});
        run(off, new GateModule(off.ctx), 1_000);
        assertTrue(off.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.GalaxyGateBuilderBuyLifeRequest),
                "off by default");
    }

    @Test
    void spinsByDarkBotsProgressRulesOrAstraBotsFixedAmount() throws Exception {
        var s = Json.MAPPER.readTree("{\"spins100\":0.2,\"spins10\":0.6,\"spins5\":0.9}");
        assertEquals(100, GateModule.spinOption(s, 0.1)[0]);
        assertEquals(10, GateModule.spinOption(s, 0.5)[0]);
        assertEquals(5, GateModule.spinOption(s, 0.8)[0]);
        assertEquals(1, GateModule.spinOption(s, 0.95)[0]);
        assertEquals(10, GateModule.spinOption(Json.MAPPER.readTree("{\"spinAmount\":10}"), 0.1)[0]);
        var multi = Json.MAPPER.readTree("{\"useMultiAt\":2}");
        assertFalse(GateModule.useMultiplier(multi, 0));
        assertTrue(GateModule.useMultiplier(multi, 1), "the window shows x2");
        assertFalse(GateModule.useMultiplier(Json.MAPPER.readTree("{}"), 5));
        WorldSnapshotGates g = new WorldSnapshotGates(0, 300_000, 100);
        assertFalse(GateModule.canSpin(Json.MAPPER.readTree("{}"), g.v, 1), "extra energy only by default");
        assertTrue(GateModule.canSpin(Json.MAPPER.readTree("{\"extraEnergyOnly\":false,\"minUridium\":1000}"), g.v, 1));
        assertFalse(GateModule.canSpin(Json.MAPPER.readTree("{\"extraEnergyOnly\":false,\"maxSpinCost\":50}"), g.v, 1),
                "a spin dearer than maxSpinCost");
    }

    /** A builder state with only energy, uridium and a spin's price. */
    record WorldSnapshotGates(orbit.world.WorldSnapshot.Gates v) {
        WorldSnapshotGates(double energy, double money, int cost) {
            this(new orbit.world.WorldSnapshot.Gates(java.util.Map.of(), money, energy, cost, List.of(), 1, 1, 0, 0, 0, 0, 0,
                    orbit.world.WorldSnapshot.Trinity.NONE));
        }
    }
}
