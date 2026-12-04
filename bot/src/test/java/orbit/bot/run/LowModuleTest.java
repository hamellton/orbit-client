package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import orbit.bot.mod.LowBoard;
import orbit.bot.mod.LowModule;
import orbit.config.BotConfig;
import orbit.config.GateCatalog;
import orbit.config.Json;
import orbit.protocol.gen.AssetCreateCommand;
import orbit.protocol.gen.AssetTypeModule;
import orbit.protocol.gen.GroupInitializationCommand;
import orbit.protocol.gen.GroupMemberInitializationCommand;
import orbit.protocol.gen.JumpRequest;
import orbit.protocol.gen.LeaveGroupRequest;
import orbit.protocol.gen.LegacyModule;
import orbit.protocol.gen.LocationModule;
import orbit.protocol.gen.MapAssetActionAvailableCommand;
import orbit.protocol.gen.ShipInitializationCommand;
import orbit.protocol.gen.ShipRemoveCommand;
import orbit.protocol.gen.ShipSelectRequest;
import orbit.world.World;
import orbit.world.maps.MapCatalog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** LoW exactly as the reference bot, but 3 Vagrants are left; the leader runs it himself, the group leaves after the entry. */
class LowModuleTest {

    static final int X3 = MapCatalog.bundled().byName("3-3").id();

    @BeforeEach
    void boards() {
        LowBoard.reset();
    }

    static BotConfig config(String json) throws Exception {
        ObjectNode s = (ObjectNode) Json.MAPPER.readTree(json);
        BotConfig c = BotConfig.empty();
        c = new BotConfig(c.schema(), "", BotConfig.Module.LOW, c.general(), c.npcs(), c.loot(), c.collect(),
                c.pet(), c.safety(), c.zones(), c.safetySpots(), c.modules(), c.extra(), c.buy(), c.session(), c.flee(),
                c.group());
        return c.withModuleSettings(BotConfig.Module.LOW.key(), s);
    }

    /** A simulated account named {@code name} on {@code map}. */
    static Sim sim(BotConfig c, String name, int map, int x, int y) {
        Sim sim = new Sim(c, map, x, y);
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.userName = name;
        si.mapId = map;
        si.factionId = 3;
        si.x = x;
        si.y = y;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        si.shield = 50_000;
        si.shieldMax = 50_000;
        sim.world.apply(si, sim.now);
        sim.now = 1_000 * Sim.MS;
        return sim;
    }

    /** The group: {id, name, map, x, y} per member, the first the leader. */
    static void group(Sim sim, Object[]... members) {
        GroupInitializationCommand g = new GroupInitializationCommand();
        g.id = 9;
        g.leaderId = (int) members[0][0];
        for (Object[] m : members) {
            GroupMemberInitializationCommand mi = new GroupMemberInitializationCommand();
            mi.id = (int) m[0];
            mi.name = (String) m[1];
            LocationModule loc = new LocationModule();
            loc.mapId = (int) m[2];
            loc.x = (int) m[3];
            loc.y = (int) m[4];
            mi.location = loc;
            g.members.add(mi);
        }
        sim.world.apply(g, sim.now);
    }

    static void relay(Sim sim, int id, int x, int y) {
        AssetCreateCommand a = new AssetCreateCommand();
        a.assetId = id;
        a.type = new AssetTypeModule();
        a.type.typeValue = World.RELAY_STATION;
        a.posX = x;
        a.posY = y;
        sim.world.apply(a, sim.now);
    }

    static void text(Sim sim, String t) {
        LegacyModule l = new LegacyModule();
        l.message = "0|A|STD|" + t;
        sim.world.apply(l, sim.now);
    }

    static void run(Sim sim, LowModule m, long ms) {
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

    static int lastSelected(Sim sim) {
        int id = 0;
        for (var p : sim.sent) {
            if (p instanceof ShipSelectRequest s) {
                id = s.targetId;
            }
        }
        return id;
    }

    @Test
    void theLeaderWaitsForTheGroupAtThePortalAndJumpsFirst() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"]}"), "Lead", X3, 5_000, 5_000);
        GateModuleTest.portal(sim, 700, GateCatalog.LOW_PORTAL, 2_000, 2_000);
        LowModule m = new LowModule(sim.ctx);
        assertEquals(X3, m.workingMap());
        run(sim, m, 30_000);
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "no jump without the group");
        assertEquals(LowBoard.Phase.GATHER, LowBoard.of("Lead").phase());
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 2_000, h.y() - 2_000) < 1_500, "near the portal: " + h.x() + "/" + h.y());
        // two in the group, one still away: no jump
        group(sim, new Object[] {1, "Lead", X3, 2_500, 2_500}, new Object[] {2, "A", X3, 2_400, 2_300},
                new Object[] {3, "B", 26, 10_000, 10_000});
        run(sim, m, 10_000);
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "B is on another map");
        group(sim, new Object[] {1, "Lead", X3, 2_500, 2_500}, new Object[] {2, "A", X3, 2_400, 2_300},
                new Object[] {3, "B", X3, 2_600, 2_200});
        run(sim, m, 20_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "jumped first");
        assertEquals(LowBoard.Phase.ENTERING, LowBoard.of("Lead").phase());
    }

    @Test
    void aMemberJumpsAfterTheLeader() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"]}"), "A", X3, 5_000, 5_000);
        GateModuleTest.portal(sim, 700, GateCatalog.LOW_PORTAL, 2_000, 2_000);
        LowModule m = new LowModule(sim.ctx);
        assertEquals(0, m.workingMap(), "nothing to do till the leader gathers");
        LowBoard.of("Lead").helper("x", "");
        group(sim, new Object[] {5, "Lead", X3, 2_500, 2_500}, new Object[] {1, "A", X3, 5_000, 5_000});
        // the leader gathers: to the portal, no jump yet
        setPhase("Lead", LowBoard.Phase.GATHER);
        assertEquals(X3, m.workingMap());
        run(sim, m, 20_000);
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest));
        // the leader is in the gate (the group packets say so): after him
        group(sim, new Object[] {5, "Lead", GateCatalog.LOW_MAP, 1_000, 12_000}, new Object[] {1, "A", X3, 5_000, 5_000});
        run(sim, m, 20_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "followed the leader");
    }

    static void legacy(Sim sim, String m) {
        LegacyModule l = new LegacyModule();
        l.message = m;
        sim.world.apply(l, sim.now);
    }

    static boolean sentLegacy(Sim sim, String m) {
        return sim.sent.stream().anyMatch(p -> p instanceof LegacyModule l && m.equals(l.message));
    }

    @Test
    void byTheJumpCpuTheLeaderGathersAnywhereAndJumpsStraightIn() throws Exception {
        MapCatalog.Portal at = MapCatalog.bundled().portals(X3).getFirst();
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"entry\":\"cpu\"}"), "Lead", X3,
                at.x() + 100, at.y());
        orbit.protocol.gen.CPUInitializationCommand cpu = new orbit.protocol.gen.CPUInitializationCommand();
        cpu.advancedJumpCPUEquipped = true;
        sim.world.apply(cpu, sim.now);
        legacy(sim, "0|A|JV|5");
        LowModule m = new LowModule(sim.ctx);
        assertEquals(0, m.workingMap(), "by the CPU: no flight to the portal on x-3");
        // the members are in the group but on other maps: enough for the CPU way
        group(sim, new Object[] {1, "Lead", X3, at.x() + 100, at.y()}, new Object[] {2, "A", 26, 10_000, 10_000},
                new Object[] {3, "B", 27, 5_000, 5_000});
        run(sim, m, 5_000);
        assertEquals(LowBoard.Phase.ENTERING, LowBoard.of("Lead").phase());
        assertTrue(sentLegacy(sim, "JCPU|GET"), "asked the jump CPU's prices");
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "no portal jump");
    }

    @Test
    void withoutAJumpCpuTheLeaderFliesToThePortalAfterAll() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"entry\":\"cpu\"}"), "Lead", X3,
                5_000, 5_000);
        GateModuleTest.portal(sim, 700, GateCatalog.LOW_PORTAL, 2_000, 2_000);
        LowModule m = new LowModule(sim.ctx);
        group(sim, new Object[] {1, "Lead", X3, 5_000, 5_000}, new Object[] {2, "A", 26, 10_000, 10_000},
                new Object[] {3, "B", 27, 5_000, 5_000});
        run(sim, m, 3_000);
        assertEquals(X3, m.workingMap(), "no CPU on the ship: the portal on x-3 for a while");
        group(sim, new Object[] {1, "Lead", X3, 2_500, 2_500}, new Object[] {2, "A", X3, 2_400, 2_300},
                new Object[] {3, "B", X3, 2_600, 2_200});
        run(sim, m, 20_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof JumpRequest), "jumped into the portal instead");
    }

    static java.util.Set<String> flags(LowModule m, String npc) {
        return m.config().npc(npc).flags();
    }

    @Test
    void theAbilityOnConvictAndFalconAndTheLeechOnTheFalconAsAstraBot() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"]}"), "Lead", GateCatalog.LOW_MAP,
                10_000, 6_000);
        sim.npc(50, "-=[ Convict ]=-", 11_000, 6_000);
        sim.npc(51, "-=[ Century Falcon ]=-", 12_000, 6_000);
        sim.npc(52, "-=[ Ravager ]=-", 13_000, 6_000);
        LowModule m = new LowModule(sim.ctx);
        String ability = BotConfig.NpcFlag.USE_ABILITY.name();
        String leech = BotConfig.NpcFlag.USE_LEECH.name();
        assertTrue(flags(m, "-=[ Convict ]=-").contains(ability));
        assertFalse(flags(m, "-=[ Convict ]=-").contains(leech));
        assertTrue(flags(m, "-=[ Century Falcon ]=-").containsAll(List.of(ability, leech)));
        assertFalse(flags(m, "-=[ Ravager ]=-").contains(ability));

        sim.config = (config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"abilityNpcs\":[\"Ravager\"],"
                + "\"leechNpcs\":[]}"));
        assertFalse(flags(m, "-=[ Convict ]=-").contains(ability), "the list as set");
        assertTrue(flags(m, "-=[ Ravager ]=-").contains(ability));
        assertFalse(flags(m, "-=[ Century Falcon ]=-").contains(leech), "no leech when none is ticked");
    }

    @Test
    void theLeechIsCraftedForCreditsWhenFewerThanFiveAsAstraBot() throws Exception {
        BotConfig.CraftRule r = LowModule.craftRule(config("{\"leader\":\"Lead\"}"));
        assertEquals("recipe_blueprint-tech-energyleech", r.recipe());
        assertEquals("tech_energy-leech", r.item());
        assertEquals(5, r.below());
        assertEquals(1, r.amount());
        r = LowModule.craftRule(config("{\"craftLeech\":{\"on\":true,\"pay\":\"uridium\",\"below\":3,\"amount\":2}}"));
        assertEquals("recipe_blueprint-tech-energyleech-uridium", r.recipe());
        assertEquals(3, r.below());
        assertEquals(2, r.amount());
        assertNull(LowModule.craftRule(config("{\"craftLeech\":{\"on\":false}}")));
    }

    @Test
    void thePrecisionTargeterCraftIsOffByDefaultAsAstraBot() throws Exception {
        assertEquals(1, LowModule.craftRules(config("{\"leader\":\"Lead\"}")).size(), "only the leech");
        var rules = LowModule.craftRules(config("{\"craftPrecision\":{\"on\":true}}"));
        assertTrue(rules.stream().anyMatch(r -> r.recipe().equals("recipe_blueprint-tech-precisiontargeter")
                && r.item().equals("tech_precision-targeter") && r.below() == 5 && r.amount() == 1));
    }

    static void setPhase(String leader, LowBoard.Phase p) throws Exception {
        var mth = LowBoard.class.getDeclaredMethod("set", LowBoard.Phase.class, long.class);
        mth.setAccessible(true);
        mth.invoke(LowBoard.of(leader), p, System.currentTimeMillis());
    }

    @Test
    void relaysOnlyWhenNoNpcIsLeftAndInSharedPluginsOrder() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"waitForAll\":false}"), "Lead",
                GateCatalog.LOW_MAP, 10_000, 6_000);
        sim.lasers("ammunition_laser_lcb-10");
        group(sim, new Object[] {1, "Lead", GateCatalog.LOW_MAP, 10_000, 6_000},
                new Object[] {2, "A", GateCatalog.LOW_MAP, 10_100, 6_000}, new Object[] {3, "B", GateCatalog.LOW_MAP, 9_900, 6_000});
        relay(sim, GateCatalog.LOW_RELAY_BASE + 1, 8_000, 6_000);
        relay(sim, GateCatalog.LOW_RELAY_BASE + 4, 14_000, 6_000);
        sim.npc(50, "-=[ Vagrant ]=-", 10_600, 6_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 5_000);
        assertEquals(50, lastSelected(sim), "the Vagrant first, no relay while an NPC lives");
        ShipRemoveCommand gone = new ShipRemoveCommand();
        gone.userId = 50;
        sim.world.apply(gone, sim.now);
        run(sim, m, 30_000);
        assertEquals(GateCatalog.LOW_RELAY_BASE + 4, lastSelected(sim), "relay 4 before relay 1 (the reference plugin's order)");
        assertTrue(m.status().contains("relay 4"), m.status());
    }

    @Test
    void relay1WaitsTillEverybodyIsIn() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"]}"), "Lead", GateCatalog.LOW_MAP, 10_000, 6_000);
        sim.lasers("ammunition_laser_lcb-10");
        group(sim, new Object[] {1, "Lead", GateCatalog.LOW_MAP, 10_000, 6_000},
                new Object[] {2, "A", X3, 2_000, 2_000}, new Object[] {3, "B", GateCatalog.LOW_MAP, 9_900, 6_000});
        relay(sim, GateCatalog.LOW_RELAY_BASE + 4, 11_000, 6_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 10_000);
        assertEquals(0, lastSelected(sim), "A is not in yet: the relay is not touched");
        assertTrue(m.status().contains("waiting until everyone enters"), m.status());
        text(sim, "The LoW Gate has been brought online!");
        run(sim, m, 10_000);
        assertEquals(GateCatalog.LOW_RELAY_BASE + 4, lastSelected(sim), "online: the relay");
        assertEquals(LowBoard.Phase.STARTED, LowBoard.of("Lead").phase());
    }

    @Test
    void threeVagrantsAreLeftAliveRoundTheFalcon() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"waitForAll\":false,\"leaveVagrants\":3}"),
                "Lead", GateCatalog.LOW_MAP, 10_000, 6_000);
        sim.lasers("ammunition_laser_lcb-10");
        sim.npc(60, "-=[ Century Falcon ]=-", 11_500, 6_000);
        sim.npc(61, "-=[ Vagrant ]=-", 10_200, 6_000);
        sim.npc(62, "-=[ Vagrant ]=-", 10_000, 6_200);
        sim.npc(63, "-=[ Vagrant ]=-", 9_800, 6_000);
        sim.npc(64, "-=[ Vagrant ]=-", 10_000, 5_800);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 3_000);
        int first = sim.sent.stream().filter(p -> p instanceof ShipSelectRequest).mapToInt(p -> ((ShipSelectRequest) p).targetId)
                .findFirst().orElse(0);
        assertTrue(first >= 61 && first <= 64, "four Vagrants about: the nearest is thinned first (the reference plugin), got " + first);
        ShipRemoveCommand gone = new ShipRemoveCommand();
        gone.userId = first;
        sim.world.apply(gone, sim.now);
        int before = sim.sent.size();
        run(sim, m, 5_000);
        List<Integer> later = sim.sent.subList(before, sim.sent.size()).stream().filter(p -> p instanceof ShipSelectRequest)
                .map(p -> ((ShipSelectRequest) p).targetId).toList();
        assertEquals(60, m.fightTarget(), "three left: the Falcon is fought");
        assertTrue(later.stream().allMatch(id -> id == 60), "three left: only the Falcon, the Vagrants let be: " + later);
        assertTrue(m.status().contains("leaving 3"), m.status());
    }

    @Test
    void theBossFirstAsAstraBotWhenSoSet() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"waitForAll\":false,"
                + "\"leaveVagrants\":3,\"falconTarget\":\"boss\"}"), "Lead", GateCatalog.LOW_MAP, 10_000, 6_000);
        sim.lasers("ammunition_laser_lcb-10");
        sim.npc(60, "-=[ Century Falcon ]=-", 11_500, 6_000);
        sim.npc(61, "-=[ Vagrant ]=-", 10_200, 6_000);
        sim.npc(62, "-=[ Vagrant ]=-", 10_000, 6_200);
        sim.npc(63, "-=[ Vagrant ]=-", 9_800, 6_000);
        sim.npc(64, "-=[ Vagrant ]=-", 10_000, 5_800);
        sim.npc(65, "-=[ Convict ]=-", 10_300, 6_100);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 3_000);
        int first = sim.sent.stream().filter(p -> p instanceof ShipSelectRequest).mapToInt(p -> ((ShipSelectRequest) p).targetId)
                .findFirst().orElse(0);
        assertEquals(60, first, "the Falcon first though the Vagrants and the Convict are nearer");
        ShipRemoveCommand boss = new ShipRemoveCommand();
        boss.userId = 60;
        sim.world.apply(boss, sim.now);
        int before = sim.sent.size();
        run(sim, m, 3_000);
        int next = sim.sent.subList(before, sim.sent.size()).stream().filter(p -> p instanceof ShipSelectRequest)
                .mapToInt(p -> ((ShipSelectRequest) p).targetId).findFirst().orElse(0);
        assertEquals(65, next, "out of sight: the Convict before the Vagrants");
    }

    @Test
    void aHelperLeavesTheGroupOnceTheGateIsOnThenGetsOutAndRests() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"mode\":\"solo\",\"between\":\"logout\"}"), "A",
                GateCatalog.LOW_MAP, 1_000, 12_000);
        group(sim, new Object[] {5, "Lead", GateCatalog.LOW_MAP, 1_100, 12_000}, new Object[] {1, "A", GateCatalog.LOW_MAP, 1_000, 12_000},
                new Object[] {6, "B", GateCatalog.LOW_MAP, 900, 12_000});
        sim.npc(70, "-=[ Marauder ]=-", 3_000, 11_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 3_000);
        assertFalse(sim.sent.stream().anyMatch(p -> p instanceof LeaveGroupRequest), "not before the start");
        text(sim, "The LoW Gate has been brought online!");
        run(sim, m, 15_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof LeaveGroupRequest), "left the group after the start");
        sim.world.apply(new orbit.protocol.gen.GroupCloseCommand(), sim.now);
        run(sim, m, 10_000);
        assertTrue(m.status().contains("waiting to die"), m.status());
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(Math.hypot(h.x() - 3_000, h.y() - 11_000) < 1_500, "close to the NPC, not shooting: " + h.x() + "/" + h.y());
        assertNull(m.restRequest());
        // destroyed, revived at the base: the rest till the leader gathers again
        sim.ctx.stats().deaths.incrementAndGet();
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.userName = "A";
        si.mapId = MapCatalog.bundled().byName("3-1").id();
        si.factionId = 3;
        si.x = 1_000;
        si.y = 1_000;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
        setPhase("Lead", LowBoard.Phase.STARTED);
        run(sim, m, 2_000);
        assertNotNull(m.restRequest(), "rests till the next run");
        assertFalse(m.restRequest().wake().getAsBoolean());
        setPhase("Lead", LowBoard.Phase.GATHER);
        assertTrue(m.restRequest().wake().getAsBoolean(), "the leader gathers: back in");
    }

    @Test
    void aHelperDiesInTheRadiationWhenTheMapShowsIt() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"mode\":\"solo\"}"), "A",
                GateCatalog.LOW_MAP, 3_000, 11_000);
        // the map's border as the server lays it: radiation outside the rectangle 1 000…20 000 × 1 000…12 100
        orbit.protocol.gen.MapAddPOICommand z = new orbit.protocol.gen.MapAddPOICommand();
        z.poiId = "rad";
        z.poiType = new orbit.protocol.gen.POITypeModule();
        z.poiType.typeValue = orbit.protocol.gen.POITypeModule.POITYPE_RADIATION;
        z.shape = (short) orbit.protocol.gen.MapAddPOICommand.SHAPETYPE_RECTANGLE;
        z.shapeCoordinates = new java.util.ArrayList<>(List.of(1_000, 1_000, 20_000, 1_000, 20_000, 12_100, 1_000, 12_100));
        z.inverted = true;
        z.active = true;
        sim.world.apply(z, sim.now);
        sim.npc(70, "-=[ Marauder ]=-", 10_000, 6_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 1_000);
        text(sim, "The LoW Gate has been brought online!");
        run(sim, m, 40_000);
        assertTrue(m.status().contains("radiation"), m.status());
        var h = sim.world.snapshot(sim.now).hero();
        assertTrue(orbit.world.maps.ZoneGeometry.inAny(sim.world.snapshot(sim.now),
                orbit.protocol.gen.POITypeModule.POITYPE_RADIATION, h.x(), h.y()), "in the radiation: " + h.x() + "/" + h.y());
    }

    @Test
    void theRunIsCountedWhenCompleted() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"waitForAll\":false}"), "Lead",
                GateCatalog.LOW_MAP, 10_000, 6_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 1_000);
        text(sim, "You’ve completed the LoW Gate. Great job!");
        run(sim, m, 1_000);
        assertTrue(m.status().contains("completed"), m.status());
        assertEquals(1, LowBoard.of("Lead").runs());
        assertEquals(LowBoard.Phase.DONE, LowBoard.of("Lead").phase());
    }

    @Test
    void theCatalogKnowsLowsNpcs() {
        GateCatalog.Gate low = GateCatalog.byMap(GateCatalog.LOW_MAP);
        assertNotNull(low);
        assertEquals(GateCatalog.LOW_PORTAL, low.portal());
        BotConfig.NpcRule falcon = GateCatalog.defaultRule(low, "-=[ Century Falcon ]=-");
        assertEquals(580, falcon.radius());
        assertTrue(falcon.has(BotConfig.NpcFlag.NO_CIRCLE));
        BotConfig.NpcRule relay = GateCatalog.defaultRule(low, World.RELAY_NAME);
        assertEquals(GateCatalog.LOW_RELAY_RADIUS, relay.radius());
        assertNull(GateCatalog.defaultRule(low, "-=[ Streuner ]=-"));
        assertEquals(List.of(100_000_104, 100_000_102, 100_000_103, 100_000_101), GateCatalog.LOW_RELAY_ORDER);
    }

    /** A helper out of the run by death and revived at the base (3-1). */
    static void revivedAtBase(Sim sim, LowModule m, String name) {
        sim.ctx.stats().deaths.incrementAndGet();
        ShipInitializationCommand si = new ShipInitializationCommand();
        si.userId = 1;
        si.userName = name;
        si.mapId = MapCatalog.bundled().byName("3-1").id();
        si.factionId = 3;
        si.x = 1_000;
        si.y = 1_000;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
    }

    @Test
    void byDefaultAHelperWaitsAtTheBaseForTheNextRun() throws Exception {
        Sim sim = sim(config("{\"leader\":\"Lead\",\"members\":[\"A\",\"B\"],\"mode\":\"solo\"}"), "A",
                GateCatalog.LOW_MAP, 1_000, 12_000);
        group(sim, new Object[] {5, "Lead", GateCatalog.LOW_MAP, 1_100, 12_000}, new Object[] {1, "A", GateCatalog.LOW_MAP, 1_000, 12_000},
                new Object[] {6, "B", GateCatalog.LOW_MAP, 900, 12_000});
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 1_000);
        text(sim, "The LoW Gate has been brought online!");
        run(sim, m, 15_000);
        sim.world.apply(new orbit.protocol.gen.GroupCloseCommand(), sim.now);
        run(sim, m, 2_000);
        revivedAtBase(sim, m, "A");
        setPhase("Lead", LowBoard.Phase.STARTED);
        run(sim, m, 2_000);
        assertNull(m.restRequest(), "stays in the game");
        assertTrue(m.status().contains("waiting for the next run at the base"), m.status());
        assertEquals(0, m.workingMap(), "stays at the base");
        setPhase("Lead", LowBoard.Phase.GATHER);
        run(sim, m, 1_000);
        assertFalse(m.status().contains("at base"), "the leader gathers: off to the portal — " + m.status());
        assertEquals(X3, m.workingMap());
    }

    @Test
    void theOverrideMakesAHelpersOwnConfigALowOneAndKeepsItsObject() throws Exception {
        BotConfig own = BotConfig.empty().withModule(BotConfig.Module.KILL);
        var helper = LowModule.override("alt1@ru1", "main@ru1");
        BotConfig c = helper.apply(own);
        assertEquals(BotConfig.Module.LOW, c.module());
        var s = c.moduleSettings(BotConfig.Module.LOW.key());
        assertEquals("helper", s.path("role").asText());
        assertEquals("main@ru1", s.path("crew").asText());
        assertEquals("alt1@ru1", s.path("account").asText());
        assertTrue(c == helper.apply(own), "the same object for the same config (the module's caches)");
        assertTrue(own == LowModule.override("x@ru1", null).apply(own), "a non-LoW config of a free account is as it is");
        BotConfig lead = LowModule.override("main@ru1", null).apply(config("{\"helpers\":[\"alt1@ru1\"]}"));
        assertEquals("main@ru1", lead.moduleSettings(BotConfig.Module.LOW.key()).path("account").asText());
    }

    @Test
    void aCrewLeaderTakesHisFreeHelpersAndToldWhyNotTheBusyOnes() throws Exception {
        java.util.List<String> asked = new java.util.ArrayList<>();
        java.util.Set<String> held = new java.util.HashSet<>();
        LowBoard.crew(new LowBoard.Crew() {
            @Override
            public String take(String leader, String helper) {
                asked.add(leader + ">" + helper);
                if (helper.equals("alt2@ru1")) {
                    return "already busy";
                }
                held.add(helper);
                return null;
            }

            @Override
            public boolean holds(String leader, String helper) {
                return held.contains(helper);
            }
        });
        BotConfig c = LowModule.override("main@ru1", null).apply(
                config("{\"helpers\":[\"alt1@ru1\",\"alt2@ru1\"],\"gatherMinutes\":1}"));
        Sim sim = sim(c, "Lead", X3, 5_000, 5_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 3_000);
        assertEquals(List.of("main@ru1>alt1@ru1", "main@ru1>alt2@ru1"), asked, "each asked once, the busy one not again at once");
        LowBoard b = LowBoard.of("main@ru1");
        assertEquals("Lead", b.leaderName());
        assertEquals(1, b.settings().path("gatherMinutes").asInt());
        assertEquals(LowBoard.Phase.GATHER, b.phase());
        // the helper in game: its name on the board, the leader invites it
        b.nick("alt1@ru1", "A");
        assertEquals(java.util.Set.of("A", "Lead"), m.config().group().players());
        assertEquals("", m.config().group().leader(), "the leader leads");
    }

    @Test
    void aCrewHelperPlaysTheLeadersSettingsAndAcceptsHim() throws Exception {
        LowBoard b = LowBoard.of("main@ru1");
        b.publish("Lead", Json.MAPPER.readTree("{\"helpers\":[\"alt1@ru1\"],\"leaveVagrants\":5,\"mode\":\"solo\"}"));
        BotConfig c = LowModule.override("alt1@ru1", "main@ru1").apply(BotConfig.empty().withModule(BotConfig.Module.KILL));
        Sim sim = sim(c, "A", MapCatalog.bundled().byName("3-1").id(), 1_000, 1_000);
        LowModule m = new LowModule(sim.ctx);
        run(sim, m, 1_000);
        assertEquals("A", b.nicks().get("alt1@ru1"), "its name on the leader's board");
        assertEquals(5, m.settings().path("leaveVagrants").asInt(), "the leader's settings");
        assertEquals("Lead", m.config().group().leader(), "the lead goes to the leader");
        assertTrue(m.config().group().players().contains("Lead"));
        assertTrue(m.status().contains("waiting for the leader"), m.status());
        setPhase("main@ru1", LowBoard.Phase.GATHER);
        run(sim, m, 1_000);
        assertEquals(X3, m.workingMap(), "the leader gathers: to the portal");
    }
}
