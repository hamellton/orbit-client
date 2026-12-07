package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;
import orbit.bot.mod.BehemothModule;
import orbit.bot.mod.SpawnMemory;
import orbit.config.BotConfig;
import orbit.config.Json;
import orbit.protocol.gen.ShipSelectRequest;
import org.junit.jupiter.api.Test;

class BehemothModuleTest {

    static final String BEHEMOTH = "\\\\ Mindfire Behemoth //";

    static BotConfig config(int changeMapSeconds) throws Exception {
        return BotConfig.empty()
                .withModule(BotConfig.Module.BEHEMOTH)
                .withGeneral(new BotConfig.General(308, null, null, null, false, false, 300, false, false))
                .withLoot(new BotConfig.Loot("ammunition_laser_ucb-100", null, 0, 0, null, true, 0))
                .withNpcs(Map.of(
                        BEHEMOTH, new BotConfig.NpcRule(590, -100, true, Set.of("IGNORE_ATTACKED", "HP_LINK"),
                                Set.of(306, 307, 308), "ammunition_laser_a-bl"),
                        "\\\\ Impulse II //", new BotConfig.NpcRule(590, 0, false, Set.of("PASSIVE"), Set.of(306, 307, 308), null)))
                .withModuleSettings("behemoth", Json.MAPPER.readTree("""
                        {"maps": [306, 307, 308], "changeMapSeconds": %d, "collectBox": true, "collectBoxConfig": 2,
                         "collectBoxFormation": "Veteran", "defenceMode": true, "killOthers": false}"""
                        .formatted(changeMapSeconds)));
    }

    @Test
    void waitsNearTheSpawnOfTheMapItIsOn() throws Exception {
        Sim sim = new Sim(config(30), 308, 10_000, 6_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        assertEquals(308, m.workingMap(), "nothing known anywhere: the map it is on, no flight");
        sim.run(m::tick, 30_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 5_700, h.y() - 2_600) <= 300, "at 3-BL's wait point: " + h);
        assertTrue(m.status().startsWith("Waiting for the Behemoth"), m.status());
    }

    @Test
    void noBehemothForTheWaitThenAnotherMap() throws Exception {
        Sim sim = new Sim(config(30), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 20_000);
        assertEquals(308, m.workingMap(), "still waiting");
        sim.run(m::tick, 20_000);
        assertTrue(m.workingMap() != 308, "30 s and none: another BL map, " + m.workingMap());
    }

    @Test
    void goesWhereTheBehemothIsDueSoonest() throws Exception {
        Sim sim = new Sim(config(30), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        long now = System.currentTimeMillis();
        mem.killed(308, 4_700, 3_900, now - 60_000); // here: back in 14 min
        mem.killed(306, 19_400, 5_800, now - 14 * 60_000); // 1-BL: back in a minute
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        assertEquals(306, m.workingMap());
    }

    @Test
    void fightsTheBehemothWhoeverOwnsItThenItsBoxThenTheNextMap() throws Exception {
        Sim sim = new Sim(config(30), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100", "ammunition_laser_a-bl");
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        sim.run(m::tick, 1_000);
        sim.npc(40, "\\\\ Impulse II //", 5_900, 2_700);
        sim.npc(77, "\\\\ Mindfire Behemoth //", 4_700, 3_900);
        sim.run(m::tick, 15_000);
        assertEquals(77, sim.hero().selected(), m.status());
        assertTrue(m.busy());
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_HP_LINK, m.petGear(), "HP Link by its row");
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof ShipSelectRequest s && s.targetId == 40), "Impulse never clicked");
        orbit.protocol.gen.ShipDestroyedCommand d = new orbit.protocol.gen.ShipDestroyedCommand();
        d.destroyedUserId = 77;
        sim.world.apply(d, sim.now);
        sim.run(m::tick, 2_000);
        assertTrue(m.status().contains("box"), m.status());
        assertEquals(1, mem.spawns(308).size());
        assertTrue(mem.spawns(308).getFirst().lastKill() > 0, "its death remembered");
        sim.run(m::tick, 30_000);
        assertTrue(m.workingMap() != 308, "here it is back in 15 min: another map first, " + m.workingMap());
    }

    @Test
    void thePetIsInUntilTheBehemothThenTheBeaconAndHpLinkWhenTheHullIsLow() throws Exception {
        // common options: petOnlyOnBehemoth, usePetCombatBeacon, PET hpLinkMinPercent 65
        BotConfig c = config(300);
        var s = c.moduleSettings("behemoth");
        s.put("petOnlyOnBehemoth", true);
        s.put("usePetCombatBeacon", true);
        s.put("hpLinkPercent", 65);
        Sim sim = new Sim(c.withModuleSettings("behemoth", s), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_a-bl");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 1_000);
        assertEquals(Boolean.FALSE, m.petOut(), "no behemoth: in");
        sim.npc(77, "\\\\ Mindfire Behemoth //", 5_000, 3_000);
        sim.run(m::tick, 3_000);
        assertEquals(Boolean.TRUE, m.petOut());
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_COMBAT_BEACON, m.petGear(), "full hull: the beacon");
        orbit.protocol.gen.AttackHitCommand hit = new orbit.protocol.gen.AttackHitCommand();
        hit.attackerId = 77;
        hit.victimId = 1;
        hit.victimHitpoints = sim.world.snapshot(sim.now).hero().health().hpMax() * 0.5;
        sim.world.apply(hit, sim.now);
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_HP_LINK, m.petGear(), "below 65 %: HP Link");
    }

    /** A player of another faction (ours is 3). */
    static void enemy(Sim sim, int id, String name, int x, int y) {
        orbit.protocol.gen.ShipCreateCommand c = new orbit.protocol.gen.ShipCreateCommand();
        c.userId = id;
        c.userName = name;
        c.factionId = 1;
        c.x = x;
        c.y = y;
        sim.world.apply(c, sim.now);
    }

    static void shoots(Sim sim, int attacker, int target) {
        orbit.protocol.gen.AttackLaserRunCommand run = new orbit.protocol.gen.AttackLaserRunCommand();
        run.attackerId = attacker;
        run.targetId = target;
        sim.world.apply(run, sim.now);
    }

    static BotConfig with(BotConfig c, String json) throws Exception {
        var s = c.moduleSettings("behemoth");
        Json.MAPPER.readTree(json).properties().forEach(e -> s.set(e.getKey(), e.getValue()));
        return c.withModuleSettings("behemoth", s);
    }

    @Test
    void onTheWayToThePointNpcFireIsNotAnsweredOnlyAtThePoint() throws Exception {
        // no fire at NPCs on the way to the point: only at the point while waiting, and only if they shoot first
        Sim sim = new Sim(config(300), 308, 12_000, 8_000); // far from 3-BL's point 5 700/2 600
        sim.holdShip = true;
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(500, "\\\\ Impulse II //", 12_200, 8_000);
        shoots(sim, 500, 1);
        sim.run(m::tick, 3_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest r && r.targetId == 500),
                "on the way: not shot back at");

        Sim at = new Sim(config(300), 308, 5_700, 2_600); // at the point
        BehemothModule m2 = new BehemothModule(at.ctx, SpawnMemory.inMemory());
        m2.workingMap();
        at.npc(500, "\\\\ Impulse II //", 5_900, 2_600);
        shoots(at, 500, 1);
        at.run(m2::tick, 3_000);
        assertTrue(at.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest r && r.targetId == 500),
                "at the point: shot back at");

        Sim cl = new Sim(config(300), 308, 5_700, 2_600); // at the point, cloaked
        orbit.protocol.gen.LegacyModule inv = new orbit.protocol.gen.LegacyModule();
        inv.message = "0|n|INV|1|1";
        cl.world.apply(inv, cl.now);
        BehemothModule m3 = new BehemothModule(cl.ctx, SpawnMemory.inMemory());
        m3.workingMap();
        cl.npc(500, "\\\\ Impulse II //", 5_900, 2_600);
        shoots(cl, 500, 1); // its attack from before the cloak, still on record
        cl.run(m3::tick, 3_000);
        assertTrue(cl.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest r && r.targetId == 500),
                "cloaked: NPCs cannot see us, a shot back would only uncloak");
    }

    @Test
    void aTrainByTheBehemothIsNotRunFromAndTheShipStandsOnTheFarSide() throws Exception {
        // a common behemoth cycle: their attacks ignored, avoidEnemyOrbit
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"avoidEnemyOrbit\": true}"), 308, 8_000, 5_700);
        sim.lasers("ammunition_laser_a-bl");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(77, BEHEMOTH, 8_000, 5_000);
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 7_000, 4_900 + i * 100);
            shoots(sim, 900 + i, 1);
        }
        sim.run(m::tick, 20_000);
        var h = sim.hero();
        assertEquals(77, h.selected(), m.status());
        assertTrue(h.x() > 8_300, "east of the behemoth, away from the train in the west: " + h);
        assertTrue(m.status().contains("other side"), m.status());
    }

    @Test
    void inTheTrainModeTheBehemothsFightHoldsItsGroundAgainstTheOffendersCircles() throws Exception {
        // live 2026-11-13: "<player> near, moving to the other side" in the behemoth's fight, the train
        // config says to stay — the runner leaves the offenders' circles alone while the module holds its ground
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true}"), 308, 8_000, 5_600);
        sim.lasers("ammunition_laser_a-bl");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 1_000);
        assertTrue(!m.holdsGround(), "no behemoth: the usual keeping off");
        sim.npc(77, BEHEMOTH, 8_000, 5_000);
        sim.run(m::tick, 2_000);
        assertTrue(m.holdsGround(), "the behemoth's fight in the train mode");

        Sim plain = new Sim(config(300), 308, 8_000, 5_600);
        BehemothModule p = new BehemothModule(plain.ctx, SpawnMemory.inMemory());
        p.workingMap();
        plain.npc(77, BEHEMOTH, 8_000, 5_000);
        plain.run(p::tick, 2_000);
        assertTrue(!p.holdsGround(), "without the train mode: as before");
    }

    @Test
    void moreEnemiesThanTheLimitSendTheShipToAnotherMap() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"trainEnemyLimit\": 2}"), 308, 8_000, 5_700);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(77, BEHEMOTH, 8_000, 5_000);
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 7_500, 5_000 + i * 100);
        }
        sim.run(m::tick, 2_000);
        assertTrue(m.workingMap() != 308, "three against a limit of two: another map, " + m.workingMap());
    }

    @Test
    void aMapSkippedForItsCrowdIsLeftAtOnceNotFlownBackToByTheLocator() throws Exception {
        // live 2026-11-14, 2-BL: 15 by the behemoth, skipped, then the locator's point took the ship into them
        Sim sim = new Sim(with(config(30), "{\"useLocator\": true, \"arriveOnTime\": true, \"trainMode\": true, "
                + "\"trainEnemyLimit\": 2}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        mem.killed(306, 19_400, 5_800, System.currentTimeMillis() - 12 * 60_000); // 1-BL in 3 min
        mem.killed(308, 4_700, 3_900, System.currentTimeMillis());
        mem.killed(307, 6_900, 5_000, System.currentTimeMillis());
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 8_000);
        assertTrue(m.status().startsWith("Waiting to depart"), m.status());
        targets(sim, 178, 175);
        sim.npc(77, BEHEMOTH, 6_000, 3_000);
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 6_300, 3_000 + i * 100);
        }
        sim.run(m::tick, 500);
        orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
        gone.userId = 77;
        sim.world.apply(gone, sim.now); // out of sight, still listed
        sim.run(m::tick, 3_000);
        assertEquals(306, m.workingMap(), "skipped here: off to 1-BL at once");
        assertTrue(!m.status().contains("locator") && !m.status().startsWith("Waiting to depart"), m.status());
    }

    @Test
    void whenASkipEndsTheMapIsChosenAgain() throws Exception {
        // live 2026-11-14: 2-BL skipped till 13:39, its behemoth due 13:42, the ship held for 3-BL's at 13:45
        Sim sim = new Sim(with(config(30), "{\"arriveOnTime\": true, \"trainMode\": true, \"trainEnemyLimit\": 2, "
                + "\"respawnSeconds\": 915}"), 307, 6_000, 4_000);
        SpawnMemory mem = SpawnMemory.inMemory();
        long now = System.currentTimeMillis();
        mem.killed(306, 19_400, 5_800, now + 17 * 60_000 - 915_000); // 1-BL due in 17 min
        mem.killed(308, 4_700, 3_900, now + 16 * 60_000 - 915_000); // 3-BL due in 16 min
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        sim.npc(77, BEHEMOTH, 6_900, 5_000);
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 6_800, 4_900 + i * 100);
        }
        sim.run(m::tick, 2_000);
        assertTrue(m.workingMap() != 307, "three by it: 2-BL skipped, " + m.workingMap());
        orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
        gone.userId = 77;
        sim.world.apply(gone, sim.now);
        for (int i = 0; i < 3; i++) {
            orbit.protocol.gen.ShipRemoveCommand t = new orbit.protocol.gen.ShipRemoveCommand();
            t.userId = 900 + i;
            sim.world.apply(t, sim.now);
        }
        arrive(sim, 306, 18_600, 6_500); // on 1-BL, held there for 3-BL's behemoth
        sim.run(m::tick, 60_000);
        assertEquals(306, m.workingMap(), "2-BL skipped: held on 1-BL meanwhile");
        sim.run(m::tick, 11 * 60_000 + 30_000);
        assertEquals(307, m.workingMap(), "the skip over: 2-BL, due first, chosen again");
    }

    @Test
    void aTrainComingWhenTheFightIsOnDoesNotSendTheShipAway() throws Exception {
        // live 2026-11-14, 2-BL 01:45: 8 by it at first, then 14 — the ship lived on and was rewarded
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"trainEnemyLimit\": 2}"), 308, 8_000, 5_700);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(77, BEHEMOTH, 8_000, 5_000);
        enemy(sim, 900, "Early", 7_500, 5_000);
        sim.run(m::tick, 3_000);
        for (int i = 1; i < 4; i++) {
            enemy(sim, 900 + i, "Train" + i, 7_500, 5_000 + i * 100);
        }
        sim.run(m::tick, 2_000);
        assertEquals(308, m.workingMap(), "the first look found one: the fight goes on");
    }

    @Test
    void aCrowdAtTheLocatorsPointSkipsTheMapUnseen() throws Exception {
        // live 2026-11-14, 1-BL: at the locator's point, the behemoth gone, the train killed the ship there
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"trainEnemyLimit\": 2, \"useLocator\": true, "
                + "\"locatorList\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 3_000);
        targets(sim, 175, BehemothModule.BEHEMOTH_NPC);
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 4_700 + i * 200, 3_900);
        }
        sim.run(m::tick, 1_000);
        assertTrue(m.workingMap() != 308, "three at its point against a limit of two: another map, " + m.workingMap());
    }

    @Test
    void theCrowdAtTheLocatorsPointIsNotCountedWhenTurnedOff() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"trainEnemyLimit\": 2, \"useLocator\": true, "
                + "\"locatorList\": true, \"trainAtLocator\": false}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 3_000);
        targets(sim, 175, BehemothModule.BEHEMOTH_NPC);
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 4_700 + i * 200, 3_900);
        }
        sim.run(m::tick, 1_000);
        assertEquals(308, m.workingMap(), "turned off: the map is kept");
    }

    @Test
    void diesTooOftenByTheBehemothThenAnotherMap() throws Exception {
        // a common death count limit
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"deathsPerSpawn\": 2}"), 308, 8_000, 5_700);
        sim.lasers("ammunition_laser_a-bl");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(77, BEHEMOTH, 8_000, 5_000);
        sim.run(m::tick, 2_000);
        sim.ctx.stats().deaths.incrementAndGet();
        m.observe();
        assertEquals(308, m.workingMap(), "one death: on");
        sim.run(m::tick, 2_000);
        sim.ctx.stats().deaths.incrementAndGet();
        m.observe();
        assertTrue(m.workingMap() != 308, "two: the map is skipped, " + m.workingMap());
    }

    @Test
    void diedBeforeTheBehemothDatesItsDeathByOurs() throws Exception {
        // live 2026-11-16, 1-BL 21:06: killed at it, left the map, its death unseen — the timer was lost
        Sim sim = new Sim(config(300), 308, 8_000, 5_700);
        sim.lasers("ammunition_laser_a-bl");
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        sim.npc(77, BEHEMOTH, 4_700, 3_900);
        sim.run(m::tick, 3_000);
        assertEquals(0, m.dueAt(308, m.wallMs()), "alive: no timer yet");
        sim.ctx.stats().deaths.incrementAndGet();
        m.observe();
        long due = m.dueAt(308, m.wallMs());
        assertTrue(due > m.wallMs() + 14 * 60_000 && due <= m.wallMs() + 16 * 60_000, "a respawn from our death: " + due);
    }

    @Test
    void playersAreLeftAloneUnlessTheConfigSaysAndThenAShooterIsAnswered() throws Exception {
        Sim off = new Sim(config(300), 308, 5_700, 2_600);
        BehemothModule quiet = new BehemothModule(off.ctx, SpawnMemory.inMemory());
        quiet.workingMap();
        enemy(off, 900, "Shooter", 6_000, 2_700);
        shoots(off, 900, 1);
        off.run(quiet::tick, 4_000);
        assertTrue(off.sent.stream().noneMatch(p -> p instanceof ShipSelectRequest s && s.targetId == 900), "off: left alone");

        Sim sim = new Sim(with(config(300), "{\"respondPlayers\": true, \"respondRadius\": 600}"), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        enemy(sim, 900, "Shooter", 6_000, 2_700);
        enemy(sim, 901, "Passer", 5_900, 2_500);
        shoots(sim, 900, 1);
        sim.run(m::tick, 4_000);
        assertEquals(900, sim.hero().selected(), m.status());
    }

    @Test
    void huntingWaitsForTheBehemothUnlessEnemiesComeFirst() throws Exception {
        String hunt = "{\"huntEnemies\": true, \"huntRadius\": 1500}";
        Sim sim = new Sim(with(config(300), hunt), 308, 8_000, 5_700);
        sim.lasers("ammunition_laser_a-bl");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(77, BEHEMOTH, 8_000, 5_000);
        enemy(sim, 900, "Enemy", 8_300, 5_800);
        sim.run(m::tick, 5_000);
        assertEquals(77, sim.hero().selected(), "the behemoth first");

        Sim first = new Sim(with(config(300), "{\"huntEnemies\": true, \"enemyFocus\": \"ENEMY\"}"), 308, 8_000, 5_700);
        BehemothModule e = new BehemothModule(first.ctx, SpawnMemory.inMemory());
        e.workingMap();
        first.npc(77, BEHEMOTH, 8_000, 5_000);
        enemy(first, 900, "Enemy", 8_300, 5_800);
        first.run(e::tick, 5_000);
        assertEquals(900, first.hero().selected(), "enemies first");
    }

    static void groupWithLeader(Sim sim, int leaderMap, int lx, int ly) {
        orbit.protocol.gen.GroupInitializationCommand g = new orbit.protocol.gen.GroupInitializationCommand();
        g.id = 9;
        g.leaderId = 50;
        for (int id : new int[] {1, 50}) {
            orbit.protocol.gen.GroupMemberInitializationCommand mm = new orbit.protocol.gen.GroupMemberInitializationCommand();
            mm.id = id;
            mm.name = id == 1 ? "me" : "Boss";
            mm.location = new orbit.protocol.gen.LocationModule();
            mm.location.mapId = id == 1 ? 308 : leaderMap;
            mm.location.x = id == 1 ? 5_700 : lx;
            mm.location.y = id == 1 ? 2_600 : ly;
            g.members.add(mm);
        }
        sim.world.apply(g, sim.now);
    }

    @Test
    void followsTheGroupLeaderToHisMapAndStaysCloseOnOurs() throws Exception {
        // common options followLeader / leaderId
        Sim sim = new Sim(with(config(300), "{\"followLeader\": true, \"leader\": \"\", \"followDistance\": 400}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        groupWithLeader(sim, 307, 6_000, 6_000);
        m.workingMap();
        sim.run(m::tick, 500);
        assertEquals(307, m.workingMap(), "the leader is on 2-BL");

        Sim here = new Sim(with(config(300), "{\"followLeader\": true, \"leader\": \"Boss\"}"), 308, 5_700, 2_600);
        BehemothModule f = new BehemothModule(here.ctx, SpawnMemory.inMemory());
        groupWithLeader(here, 308, 9_000, 6_000);
        f.workingMap();
        here.run(f::tick, 20_000);
        var h = here.hero();
        assertTrue(Math.hypot(h.x() - 9_000, h.y() - 6_000) <= 450, "by the leader: " + h);
        assertTrue(f.status().contains("Following leader"), f.status());
    }

    @Test
    void theRoleDecidesWhoFollowsAndTheListNamesWhom() throws Exception {
        // a Behemoth train (2026-12-06, as common tagged-player and follow options): role FOLLOWER follows the
        // first of «followPlayers» found; LEADER never follows, even with the older followLeader still set
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        assertTrue(BehemothModule.follower(json.readTree("{\"followLeader\": true}")), "configs before the role");
        assertFalse(BehemothModule.follower(json.readTree("{\"role\": \"LEADER\", \"followLeader\": true}")));
        assertTrue(BehemothModule.follower(json.readTree("{\"role\": \"FOLLOWER\"}")));

        Sim sim = new Sim(with(config(300), "{\"role\": \"FOLLOWER\", \"leader\": \"Nobody\", \"followPlayers\": [\"Someone\", \"boss\"]}"),
                308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        groupWithLeader(sim, 307, 6_000, 6_000);
        m.workingMap();
        sim.run(m::tick, 500);
        assertEquals(307, m.workingMap(), "«boss» from the list (any case) is in the group, on 2-BL");

        Sim lead = new Sim(with(config(300), "{\"role\": \"LEADER\", \"followLeader\": true}"), 308, 5_700, 2_600);
        BehemothModule l = new BehemothModule(lead.ctx, SpawnMemory.inMemory());
        groupWithLeader(lead, 307, 6_000, 6_000);
        l.workingMap();
        lead.run(l::tick, 500);
        assertFalse(l.status().contains("leader"), "the leader works on its own: " + l.status());
    }

    @Test
    void aDeadLeaderIsNotFollowedForTheSecondsToFightOn() throws Exception {
        // a common "fight on after the leader dies" timer: the leader died (hull 0) on 2-BL — the follower stays on 3-BL a while
        Sim sim = new Sim(with(config(300), "{\"role\": \"FOLLOWER\", \"fightOnAfterLeaderSeconds\": 20}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        groupWithLeader(sim, 307, 6_000, 6_000);
        orbit.protocol.gen.GroupInitializationCommand g = new orbit.protocol.gen.GroupInitializationCommand();
        g.id = 9;
        g.leaderId = 50;
        for (int id : new int[] {1, 50}) {
            orbit.protocol.gen.GroupMemberInitializationCommand mm = new orbit.protocol.gen.GroupMemberInitializationCommand();
            mm.id = id;
            mm.name = id == 1 ? "me" : "Boss";
            mm.location = new orbit.protocol.gen.LocationModule();
            mm.location.mapId = id == 1 ? 308 : 307;
            mm.health = new orbit.protocol.gen.HealthModule();
            mm.health.hp = id == 1 ? 1000 : 0;
            mm.health.hpMax = 1000;
            g.members.add(mm);
        }
        sim.world.apply(g, sim.now);
        m.workingMap();
        sim.run(m::tick, 2_000);
        assertEquals(308, m.workingMap(), "the fight goes on here: " + m.status());
        groupWithLeader(sim, 307, 6_000, 6_000); // revived (hull unknown again)
        sim.run(m::tick, 5_000);
        assertEquals(308, m.workingMap(), "still the seconds after his death");
        sim.run(m::tick, 25_000);
        assertEquals(307, m.workingMap(), "after the seconds — to the leader again");
    }

    static void friendOnMap(Sim sim, int id, String name, int map) {
        orbit.protocol.gen.ContactListEntryModule e = new orbit.protocol.gen.ContactListEntryModule();
        e.typeCommand = new orbit.protocol.gen.ContactListEntryTypeCommand();
        e.typeCommand.userId = id;
        orbit.protocol.gen.ContactListEntryTypeModule t = new orbit.protocol.gen.ContactListEntryTypeModule();
        t.entryType = orbit.protocol.gen.ContactListEntryTypeModule.CONTACTLISTENTRYTYPE_FRIEND;
        e.typeCommand.contactEntryTypes.add(t);
        e.attributeCommand = new orbit.protocol.gen.ContactListEntryAttributeCommand();
        e.attributeCommand.userId = id;
        orbit.protocol.gen.ContactListEntryAttributeNameModule n = new orbit.protocol.gen.ContactListEntryAttributeNameModule();
        n.userName = name;
        orbit.protocol.gen.ContactListEntryAttributeOnlineModule o = new orbit.protocol.gen.ContactListEntryAttributeOnlineModule();
        o.online = true;
        e.attributeCommand.attributes.add(n);
        e.attributeCommand.attributes.add(o);
        orbit.protocol.gen.ContactListUpdateContactsCommand u = new orbit.protocol.gen.ContactListUpdateContactsCommand();
        u.contacts.add(e);
        sim.world.apply(u, sim.now);
        // the map comes later on its own, as the server sends a contact's move
        orbit.protocol.gen.ContactListEntryAttributeCommand moved = new orbit.protocol.gen.ContactListEntryAttributeCommand();
        moved.userId = id;
        orbit.protocol.gen.ContactListEntryAttributeMapModule m = new orbit.protocol.gen.ContactListEntryAttributeMapModule();
        m.currentMap = map;
        moved.attributes.add(m);
        sim.world.apply(moved, sim.now);
    }

    @Test
    void aLeaderOutsideTheGroupIsFoundByTheFriendListsMapOrTheProgramsBoard() throws Exception {
        // a common follow approach: the friend list tells an online contact's map; the program's own accounts tell theirs
        Sim sim = new Sim(with(config(300), "{\"role\": \"FOLLOWER\", \"leader\": \"Boss\"}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        friendOnMap(sim, 50, "Boss", 307);
        m.workingMap();
        sim.run(m::tick, 500);
        assertEquals(307, m.workingMap(), "the friend list says 2-BL");

        Sim off = new Sim(with(config(300), "{\"role\": \"FOLLOWER\", \"leader\": \"Boss\", \"followContacts\": false}"),
                308, 5_700, 2_600);
        BehemothModule o = new BehemothModule(off.ctx, SpawnMemory.inMemory());
        friendOnMap(off, 50, "Boss", 307);
        o.workingMap();
        off.run(o::tick, 500);
        assertTrue(o.workingMap() != 307 || !o.status().contains("Following"), "the friend list not used: " + o.status());

        Sim prog = new Sim(with(config(300), "{\"role\": \"FOLLOWER\", \"leader\": \"Chief\"}"), 308, 5_700, 2_600);
        BehemothModule p = new BehemothModule(prog.ctx, SpawnMemory.inMemory());
        orbit.bot.mod.FollowBoard.write(77, "Chief", 306, 9_000, 6_000, null, true, prog.now / 1_000_000);
        p.workingMap();
        prog.run(p::tick, 500);
        assertEquals(306, p.workingMap(), "an account of the same program on 1-BL");
    }

    @Test
    void arrivingOnTimeWaitsOnItsOwnMapUntilTheFlightLeavesJustEnough() throws Exception {
        // a reference behemoth cycle log: «due in 129s, travel 130s, lead 0s»
        Sim sim = new Sim(with(config(30), "{\"arriveOnTime\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        long now = System.currentTimeMillis();
        mem.killed(308, 4_700, 3_900, now - 60_000); // here: in 14 min
        mem.killed(306, 19_400, 5_800, now - 30_000); // 1-BL: in 14.5 min
        mem.killed(307, 6_900, 5_000, now - 11 * 60_000); // 2-BL: in 4 min — the next
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        assertEquals(308, m.workingMap(), "4 min to go, the flight 90 s: waits here");
        sim.run(m::tick, 10_000);
        assertTrue(m.status().startsWith("Waiting to depart to 2-BL"), m.status());
        sim.run(m::tick, 140_000);
        assertEquals(307, m.workingMap(), "time to go");
    }

    @Test
    void aBehemothNobodySawComeIsTakenAsKilledAndTheNextOneIsDueARespawnOn() throws Exception {
        Sim sim = new Sim(with(config(30), "{\"arriveOnTime\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        long now = System.currentTimeMillis();
        mem.killed(307, 6_900, 5_000, now - 20 * 60_000); // due 5 min ago, not watched
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long due = m.dueAt(307, m.wallMs());
        assertTrue(due - m.wallMs() > 9 * 60_000 && due - m.wallMs() <= 10 * 60_000, "rolled on: " + (due - m.wallMs()));
        Sim plain = new Sim(config(30), 308, 5_700, 2_600);
        BehemothModule p = new BehemothModule(plain.ctx, mem);
        assertTrue(p.dueAt(307, p.wallMs()) <= p.wallMs(), "without the setting: as before, a time already past");
    }

    static void uridium(Sim sim, double u) {
        orbit.protocol.gen.AttributeCreditsUpdateCommand c = new orbit.protocol.gen.AttributeCreditsUpdateCommand();
        c.credits = 1_000_000;
        c.uridium = (int) u;
        sim.world.apply(c, sim.now);
    }

    @Test
    void theUridiumOfAKillCountsABehemothThatLeftTheViewAsDead() throws Exception {
        // a reference behemoth cycle's «behemoth_uri_reward» > 5 000
        Sim sim = new Sim(config(300), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        uridium(sim, 100_000);
        sim.run(m::tick, 500);
        sim.npc(77, BEHEMOTH, 9_500, 2_600); // far: its going is no proof of death
        sim.run(m::tick, 500);
        orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
        gone.userId = 77;
        sim.world.apply(gone, sim.now);
        sim.run(m::tick, 1_000);
        assertTrue(mem.spawns(308).getFirst().lastKill() == 0, "out of view only");
        uridium(sim, 105_700);
        sim.run(m::tick, 500);
        assertTrue(mem.spawns(308).getFirst().lastKill() > 0, "the reward came: dead");
        assertEquals(1, sim.ctx.stats().kills.get());
    }

    @Test
    void cloakedOnTheWayToThePointEvenWithAnNpcLockedOn() throws Exception {
        // live 2026-11-14 on int1: after a revive Attend IX locked on by the 1-BL point, no cloak came, it killed the ship
        Sim sim = new Sim(with(config(300), "{\"useCloak\": true}"), 308, 12_000, 8_000); // far from the point
        sim.holdShip = true;
        sim.lasers("ammunition_laser_ucb-100", orbit.config.ItemCatalog.CLOAK_BAR);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(500, "\\\\ Attend IX //", 12_400, 8_000);
        shoots(sim, 500, 1); // it has us as its target
        sim.run(m::tick, 3_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.MenuActionRequest a
                && a.menuItemId.equals(orbit.config.ItemCatalog.CLOAK_BAR)), "cloaked on the way, the lock is no reason to wait");
    }

    @Test
    void cloakedBetweenMapsToo() throws Exception {
        // the cloak is wanted between maps too: the runner flies 2-8 → BL, the cloak is used on the way
        Sim sim = new Sim(with(config(300), "{\"useCloak\": true}"), 24, 11_200, 1_200);
        sim.lasers("ammunition_laser_ucb-100", orbit.config.ItemCatalog.CLOAK_BAR);
        BotRunner r = new BotRunner(sim.ctx, () -> false, x -> { });
        sim.run(r::tick, 8_000);
        assertEquals(24, sim.hero().map(), "still on its way");
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.MenuActionRequest a
                && a.menuItemId.equals(orbit.config.ItemCatalog.CLOAK_BAR)), "cloaked on the way between maps");
    }

    @Test
    void cloakedWhileWaitingInTheCloakFormation() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"useCloak\": true, \"cloakFormation\": \"drone_formation_f-11-he\"}"),
                308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100", orbit.config.ItemCatalog.CLOAK_BAR);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 3_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.MenuActionRequest a
                && a.menuItemId.equals(orbit.config.ItemCatalog.CLOAK_BAR)), "cloaked");
        assertEquals("drone_formation_f-11-he", sim.ctx.ship().wanted().formation(), "Heart");
    }

    @Test
    void aCloakThatNeverComesCostsFewCharges() throws Exception {
        // live 2026-11-14 on int1: a charge every 15 s and no cloak (5 in 75 s) after a death
        Sim sim = new Sim(with(config(300), "{\"useCloak\": true}"), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100", orbit.config.ItemCatalog.CLOAK_BAR);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 10 * 60_000);
        long uses = sim.sent.stream().filter(p -> p instanceof orbit.protocol.gen.MenuActionRequest a
                && a.menuItemId.equals(orbit.config.ItemCatalog.CLOAK_BAR)).count();
        assertTrue(uses >= 2 && uses <= 5, "a minute apart, a rest after two misses: " + uses);
    }

    @Test
    void thePetsBeaconByTheSpawnJustBeforeTheBehemoth() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"beaconBeforeSeconds\": 10}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        mem.killed(308, 4_700, 3_900, System.currentTimeMillis() - 15 * 60_000 + 30_000); // due in 30 s
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        sim.run(m::tick, 5_000);
        assertEquals(-1, m.petGear(), "25 s to go: not yet");
        sim.run(m::tick, 30_000);
        assertEquals(orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_COMBAT_BEACON, m.petGear());
        assertEquals(Boolean.TRUE, m.petOut());
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 4_700, h.y() - 3_900) <= 450, "by the spawn: " + h);
    }

    @Test
    void fightsByTheWaitPointDoNotStartTheWaitAgain() throws Exception {
        // live 2026-11-13, 2-BL: Impulse II by the wait point shot at the ship, each fight back started the
        // 30 s wait afresh — the bot would never have left the map
        Sim sim = new Sim(config(30), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 1_000);
        for (int i = 0; i < 3; i++) {
            sim.npc(40 + i, "\\\\ Impulse II //", 6_400, 2_600);
            shoots(sim, 40 + i, 1);
            sim.run(m::tick, 6_000);
            orbit.protocol.gen.ShipDestroyedCommand d = new orbit.protocol.gen.ShipDestroyedCommand();
            d.destroyedUserId = 40 + i;
            sim.world.apply(d, sim.now);
            sim.run(m::tick, 4_000);
        }
        sim.run(m::tick, 5_000);
        assertTrue(m.workingMap() != 308, "36 s on the map, three fights: on to another map, " + m.workingMap());
    }

    static void arrive(Sim sim, int map, int x, int y) {
        orbit.protocol.gen.ShipInitializationCommand si = new orbit.protocol.gen.ShipInitializationCommand();
        si.userId = 1;
        si.mapId = map;
        si.factionId = 3;
        si.x = x;
        si.y = y;
        si.speed = 400;
        si.hitPoints = 100_000;
        si.hitMax = 100_000;
        sim.world.apply(si, sim.now);
    }

    @Test
    void aMapNobodyLookedAtComesBeforeOneJustFoundEmpty() throws Exception {
        // live 2026-11-13: 1-BL empty, 2-BL empty — back to 1-BL, 3-BL never looked at
        Sim sim = new Sim(config(30), 306, 19_100, 7_900);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        assertEquals(306, m.workingMap());
        sim.run(m::tick, 40_000);
        assertEquals(307, m.workingMap(), "1-BL empty: the next");
        sim.now += 390_000 * Sim.MS; // as live: 6.5 min later the 2-BL wait runs out
        arrive(sim, 307, 5_200, 5_700);
        sim.run(m::tick, 40_000);
        assertEquals(308, m.workingMap(), "2-BL empty: 3-BL, not back to 1-BL");
    }

    @Test
    void fromTheBaseTheNearestBlMapFirst() throws Exception {
        // live 2026-11-13: logged in on 2-8, the ship went to 1-BL through 2-BL
        Sim sim = new Sim(config(30), 28, 11_200, 11_100); // our company's x-8: 3-8
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        assertEquals(308, m.workingMap(), "3-8 → 3-BL is one jump");
    }

    /** A pet out with the enemy locator. */
    static void locatorPet(Sim sim) {
        orbit.protocol.gen.PetInitializationCommand init = new orbit.protocol.gen.PetInitializationCommand();
        init.hasPet = true;
        init.hasFuel = true;
        init.petIsAlive = true;
        sim.world.apply(init, sim.now);
        orbit.protocol.gen.PetHeroActivationCommand a = new orbit.protocol.gen.PetHeroActivationCommand();
        a.ownerId = 1;
        a.petId = 500;
        a.petName = "P";
        a.x = sim.hero().x();
        a.y = sim.hero().y();
        sim.world.apply(a, sim.now);
        orbit.protocol.gen.PetGearAddCommand add = new orbit.protocol.gen.PetGearAddCommand();
        add.gearType = new orbit.protocol.gen.PetGearTypeModule();
        add.gearType.typeValue = (short) orbit.protocol.gen.PetGearTypeModule.PETGEARTYPE_ENEMY_LOCATOR;
        add.enabled = true;
        sim.world.apply(add, sim.now);
    }

    static void locator(Sim sim, int x, int y) {
        orbit.protocol.gen.PetGearLocatorUpdate u = new orbit.protocol.gen.PetGearLocatorUpdate();
        u.x = x;
        u.y = y;
        sim.world.apply(u, sim.now);
    }

    @Test
    void theLocatorsPointIsFlownTo() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 6_000);
        locator(sim, 15_000, 9_000);
        sim.run(m::tick, 1_000);
        assertTrue(m.status().contains("by the locator"), m.status());
        assertEquals(15_000, (int) sim.ctx.nav().destination().x());
    }

    @Test
    void npcsShootingOneAfterAnotherDoNotKeepTheShipPastTheWait() throws Exception {
        // live 2026-11-13, 3-BL: Attend IX one after another, the ship stayed over two minutes
        Sim sim = new Sim(config(30), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 1_000);
        for (int i = 0; i < 10; i++) {
            sim.npc(40 + i, "\\\\ Impulse II //", 6_300, 2_600 + i * 50);
            shoots(sim, 40 + i, 1);
            sim.run(m::tick, 5_000);
        }
        assertTrue(m.workingMap() != 308, "51 s, ten shooting one after another: on to another map, " + m.workingMap());
    }

    @Test
    void theWaitCountsFromComingToTheMapEvenIfTheWaitPointIsNeverReached() throws Exception {
        // live 2026-11-13, 2-BL: fights and players kept the ship off the point — the wait never began
        Sim sim = new Sim(config(30), 308, 9_000, 6_000);
        sim.lasers("ammunition_laser_ucb-100");
        sim.holdShip = true; // it never gets to the point
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 60_000);
        assertEquals(308, m.workingMap(), "a minute more for a way longer than reckoned");
        sim.run(m::tick, 60_000);
        assertTrue(m.workingMap() != 308, "the wait ran out though the point was not reached, " + m.workingMap());
    }

    @Test
    void anNpcShootingAtUsWhileWaitingIsFoughtBack() throws Exception {
        Sim sim = new Sim(config(300), 308, 5_700, 2_600);
        sim.lasers("ammunition_laser_ucb-100");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(40, "\\\\ Impulse II //", 6_000, 2_700);
        sim.run(m::tick, 3_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof ShipSelectRequest s && s.targetId == 40), "quiet: left alone");
        orbit.protocol.gen.AttackLaserRunCommand run = new orbit.protocol.gen.AttackLaserRunCommand();
        run.attackerId = 40;
        run.targetId = 1;
        sim.world.apply(run, sim.now);
        sim.run(m::tick, 3_000);
        assertEquals(40, sim.hero().selected(), m.status());
        sim.run(m::tick, 6_000);
        var h = sim.hero();
        // live 2026-11-13: an Attend kept off at its radius took the ship off the point — now shot back in place
        assertTrue(Math.hypot(h.x() - 5_700, h.y() - 2_600) <= 300, "still at the wait point: " + h);
    }

    @Test
    void enemiesByTheWaitPointMakeTheShipWaitOnTheFreeSideOfTheSpawn() throws Exception {
        // wait at a point near the behemoth on the side where nobody is
        Sim sim = new Sim(with(config(300), "{\"freeSide\": true, \"freeSideRadius\": 2000}"), 308, 4_000, 8_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        for (int i = 0; i < 4; i++) {
            enemy(sim, 900 + i, "Train" + i, 5_700 + i * 100, 2_600);
        }
        sim.run(m::tick, 30_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 5_700, h.y() - 2_600) > 3_000, "away from the train at the wait point: " + h);
        double fromSpawn = Math.hypot(h.x() - 4_700, h.y() - 3_900);
        assertTrue(fromSpawn > 1_600 && fromSpawn < 2_400, "on the ring round the spawn: " + h + ", " + (int) fromSpawn);
        assertTrue(m.status().startsWith("Waiting for the Behemoth"), m.status());
    }

    @Test
    void withoutEnemiesTheFreeSideIsTheWaitPoint() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"freeSide\": true}"), 308, 4_000, 8_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 30_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 5_700, h.y() - 2_600) <= 300, "at the wait point: " + h);
    }

    @Test
    void whileWaitingTheWayToTheWaitPointKeepsOffTheSpawn() throws Exception {
        // live 2026-11-13, 3-BL: from the portal 15/122 to the wait point 57/26 the way ran past the spawn 47/39,
        // where a train stood — killed twice
        Sim sim = new Sim(with(config(300), "{\"avoidSpawn\": true, \"avoidSpawnRadius\": 1500}"), 308, 1_500, 12_200);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        sim.ctx.nav().setAvoidedPlayers(m::avoidCircles);
        m.workingMap();
        double[] nearest = {Double.MAX_VALUE};
        sim.run(() -> {
            m.tick();
            var h = sim.hero();
            nearest[0] = Math.min(nearest[0], Math.hypot(h.x() - 4_700, h.y() - 3_900));
        }, 40_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 5_700, h.y() - 2_600) <= 300, "at the wait point: " + h);
        var circles = m.avoidCircles();
        assertEquals(1, circles.size());
        double r = circles.getFirst()[2];
        assertTrue(r < 1_500 && r > 1_200, "smaller than asked: the wait point is 1 640 from the spawn, " + r);
        assertTrue(nearest[0] >= r - 150, "never through the spawn's circle: " + (int) nearest[0]);
        sim.npc(77, BEHEMOTH, 4_700, 3_900);
        sim.run(m::tick, 500);
        assertTrue(m.avoidCircles().isEmpty(), "the behemoth there: no circle");
    }

    @Test
    void aLongerWayThanStraightStillGivesTheWholeWaitAtThePoint() throws Exception {
        // live 2026-11-13, 2-BL: a detour round the server's zones ate the wait, the ship left the point in 0.5 s
        Sim sim = new Sim(config(2), 308, 1_500, 12_200);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        // a big circle across the straight way: the detour takes far longer than the straight line
        sim.ctx.nav().setAvoidedPlayers(() -> java.util.List.of(new double[] {3_600, 7_400, 2_600}));
        m.workingMap();
        long[] at = {0};
        for (int i = 0; i < 600 && at[0] == 0; i++) {
            sim.run(m::tick, 100);
            var h = sim.hero();
            if (Math.hypot(h.x() - 5_700, h.y() - 2_600) <= 250) {
                at[0] = sim.now;
            }
        }
        assertTrue(at[0] > 0, "reached the point");
        sim.run(m::tick, 1_000);
        assertEquals(308, m.workingMap(), "waiting at the point: " + m.status());
        sim.run(m::tick, 2_000);
        assertTrue(m.workingMap() != 308, "then the next map");
    }

    @Test
    void enemiesFarAwayDoNotMoveTheShipOffTheWaitPoint() throws Exception {
        // live 2026-11-13, 1-BL: "enemies by the wait point (12033 from the nearest), moving to the free side"
        Sim sim = new Sim(with(config(300), "{\"freeSide\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        enemy(sim, 900, "FarAway", 18_000, 11_000);
        sim.run(m::tick, 20_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 5_700, h.y() - 2_600) <= 300, "still at the wait point: " + h);
    }

    @Test
    void theShipWaitsAwayFromTheWaysPortalToSpawnTheTrainsFly() throws Exception {
        // a point near the behemoth but not on the portal's side, so a train does not touch the ship
        Sim sim = new Sim(with(config(300), "{\"awayFromPortals\": true, \"freeSideRadius\": 2000}"), 308, 4_000, 6_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 30_000);
        var h = sim.hero();
        // 3-BL: the spawn 47/39, portals 15/122, 194/118, 140/31 — the free corner is to the north-west
        assertTrue(h.x() < 4_700 && h.y() < 3_900, "north-west of the spawn: " + h);
        assertTrue(Math.abs(Math.hypot(h.x() - 4_700, h.y() - 3_900) - 2_000) < 400, "on the ring: " + h);
        for (var q : sim.ctx.maps().portals(308)) {
            double d = orbit.bot.nav.Navigator.distanceToSegment(h.x(), h.y(), q.x(), q.y(), 4_700, 3_900);
            assertTrue(d > 1_500, "away from the way from " + q + ": " + (int) d);
        }
    }

    @Test
    void theFreeSideKeepsOffTheTrainsWays() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"awayFromPortals\": true, \"freeSide\": true}"), 308, 4_000, 6_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 30_000);
        var at = sim.hero();
        enemy(sim, 900, "Train", at.x(), at.y());
        sim.run(m::tick, 30_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - at.x(), h.y() - at.y()) > 1_500, "off the enemy: " + h);
        for (var q : sim.ctx.maps().portals(308)) {
            double d = orbit.bot.nav.Navigator.distanceToSegment(h.x(), h.y(), q.x(), q.y(), 4_700, 3_900);
            assertTrue(d >= 900, "still off the way from " + q + ": " + (int) d);
        }
    }

    @Test
    void byDefaultTheLocatorsNothingDoesNotCutTheWaitShort() throws Exception {
        // the ship reached the point and did not wait although the config said to wait
        Sim sim = new Sim(with(config(30), "{\"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 6_000);
        locator(sim, -1, -1);
        sim.run(m::tick, 5_000);
        locator(sim, -1, -1);
        sim.run(m::tick, 5_000);
        assertEquals(308, m.workingMap(), "the config's 30 s: still waiting");
        sim.run(m::tick, 20_000);
        assertTrue(m.workingMap() != 308, "then the next map");
    }

    @Test
    void byTheLocatorsPointTheShipStaysInsteadOfGoingBackToTheWaitPoint() throws Exception {
        // live 2026-11-13, 2-BL: the locator showed the behemoth at its spawn, the wait took the ship back
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 6_000);
        for (int i = 0; i < 20; i++) {
            locator(sim, 9_000, 6_000);
            sim.run(m::tick, 2_000);
        }
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 9_000, h.y() - 6_000) < 900, "by the locator's point: " + h);
        assertTrue(m.status().contains("locator"), m.status());
    }

    @Test
    void aTrainCampingTheSpawnWithTheBehemothUnseenSetsItsTimer() throws Exception {
        // a train flew to 3-BL to kill the behemoth while the ship left: the bot had no timers
        Sim sim = new Sim(with(config(300), "{\"trainTimer\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        for (int i = 0; i < 4; i++) {
            enemy(sim, 900 + i, "Train" + i, 4_700 + i * 100, 3_900);
        }
        sim.run(m::tick, 10_000);
        assertEquals(0, m.dueAt(308, m.wallMs()), "10 s: not yet");
        sim.run(m::tick, 15_000);
        long due = m.dueAt(308, m.wallMs());
        assertTrue(due - m.wallMs() > 13 * 60_000, "killed by them: the next in about 15 min, " + (due - m.wallMs()));
    }

    @Test
    void aTrainComingToTheSpawnKeepsTheShipWaiting() throws Exception {
        // do not leave while a train is coming to us
        Sim sim = new Sim(with(config(5), "{\"waitForTrain\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        for (int i = 0; i < 3; i++) {
            enemy(sim, 900 + i, "Train" + i, 7_500 + i * 100, 5_500);
        }
        sim.run(m::tick, 20_000);
        assertEquals(308, m.workingMap(), "the wait is over, a train comes: waiting on");
        for (int i = 0; i < 3; i++) {
            orbit.protocol.gen.ShipRemoveCommand r = new orbit.protocol.gen.ShipRemoveCommand();
            r.userId = 900 + i;
            sim.world.apply(r, sim.now);
        }
        sim.run(m::tick, 10_000);
        assertEquals(308, m.workingMap(), "out of sight a moment (the edge of the view): still waiting");
        sim.run(m::tick, 40_000);
        assertTrue(m.workingMap() != 308, "gone for good: on to the next map");
    }

    @Test
    void aMapWhoseTimeIsUnknownIsWaitedOnUntilItsBehemothComes() throws Exception {
        // 2-BL's time unknown, two minutes there and on, again and again all night
        Sim sim = new Sim(with(config(30), "{\"waitUnknown\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 5 * 60_000);
        assertEquals(308, m.workingMap(), "nothing known here or anywhere: waiting on");
        assertTrue(m.status().startsWith("Waiting for the Behemoth: time unknown"), "why, not «0 s»: " + m.status());
    }

    @Test
    void aMapWhoseTimeIsUnknownIsLeftForAKnownOneInTime() throws Exception {
        Sim sim = new Sim(with(config(30), "{\"waitUnknown\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        mem.killed(306, 19_400, 5_800, m.wallMs() - 900_000 + 4 * 60_000); // 1-BL's due in 4 min
        m.workingMap();
        sim.run(m::tick, 60_000);
        assertEquals(308, m.workingMap(), "1-BL's not yet: on here");
        sim.run(m::tick, 3 * 60_000);
        assertEquals(306, m.workingMap(), "time to fly to the known one");
    }

    @Test
    void theSpawnIsKeptOffOnTheWayToTheNextMapToo() throws Exception {
        // live 2026-11-13, 3-BL: from the wait point 36/21 to the 2-BL portal the way ran past the spawn
        Sim sim = new Sim(with(config(2), "{\"avoidSpawn\": true, \"awayFromPortals\": true}"), 308, 3_600, 2_100);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 20_000);
        assertTrue(m.workingMap() != 308, "the wait is over: off to another map");
        m.pause();
        assertEquals(1, m.avoidCircles().size(), "still keeping off the spawn on the way to the portal");
    }

    @Test
    void enemiesInSightAreFlownRoundAndKeepTheShipAtItsPoint() throws Exception {
        // live 2026-11-13, 2-BL: off to the portal straight at a train coming from it — killed in 2 s
        Sim sim = new Sim(with(config(2), "{\"avoidEnemies\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        enemy(sim, 900, "Coming", 9_000, 4_000);
        sim.run(m::tick, 10_000);
        assertEquals(308, m.workingMap(), "an enemy 3 600 away: not setting off");
        assertTrue(m.avoidCircles().stream().anyMatch(c -> c[0] == 9_000 && c[1] == 4_000), "his circle flown round");
        orbit.protocol.gen.ShipRemoveCommand r = new orbit.protocol.gen.ShipRemoveCommand();
        r.userId = 900;
        sim.world.apply(r, sim.now);
        sim.run(m::tick, 1_000);
        assertTrue(m.workingMap() != 308, "gone: off");
    }

    /** A preferred zone of one cell column on 3-BL: x 18 900–19 600, y 600–2 400 (resolution 30). */
    static BotConfig.ZoneGrid cornerZone() {
        java.util.List<String> rows = new java.util.ArrayList<>();
        for (int y = 0; y < 30; y++) {
            StringBuilder r = new StringBuilder(".".repeat(30));
            if (y >= 2 && y <= 5) {
                r.setCharAt(27, '#');
            }
            rows.add(r.toString());
        }
        return new BotConfig.ZoneGrid(30, rows);
    }

    @Test
    void theShipWaitsInTheConfigsPreferredZoneAsAstraBotDoes() throws Exception {
        // a reference «Moving to behe zone»: a behemoth profile waits in the preferred zone, far from the spawn
        BotConfig c = with(config(300), "{\"waitInZone\": true}")
                .withZones(Map.of(308, new BotConfig.Zones(cornerZone(), null)));
        Sim sim = new Sim(c, 308, 15_000, 6_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 30_000);
        var h = sim.hero();
        assertTrue(h.x() > 18_600 && h.x() < 19_900 && h.y() > 500 && h.y() < 2_600, "in the zone: " + h);
    }

    @Test
    void theTrainsWaysAreFlownRoundButTheirEndsLeftOpen() throws Exception {
        // trains fly the shortest way from the portal to the behemoth, so the ship flies another way
        Sim sim = new Sim(with(config(300), "{\"avoidTrainPaths\": true}"), 308, 15_000, 6_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        var circles = m.avoidCircles();
        assertTrue(circles.size() > 10, "circles along the ways: " + circles.size());
        for (var q : sim.ctx.maps().portals(308)) {
            for (double[] c : circles) {
                assertTrue(Math.hypot(c[0] - q.x(), c[1] - q.y()) > c[2], "the portal " + q + " is open");
                assertTrue(Math.hypot(c[0] - 4_700, c[1] - 3_900) > c[2], "the spawn is open");
            }
        }
    }

    @Test
    void inTheZoneModeAFreerPlaceIsLookedForInTheZoneNotByTheSpawn() throws Exception {
        // live 2026-11-13, 2-BL: from the zone by the edge the free side took the ship to the spawn's ring
        BotConfig c = with(config(300), "{\"waitInZone\": true, \"freeSide\": true, \"dodgeEnemies\": false}")
                .withZones(Map.of(308, new BotConfig.Zones(cornerZone(), null)));
        Sim sim = new Sim(c, 308, 15_000, 6_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 30_000);
        var at = sim.hero();
        enemy(sim, 900, "Train", at.x(), at.y() + 300);
        sim.run(m::tick, 20_000);
        var h = sim.hero();
        assertTrue(h.x() > 18_600 && h.x() < 19_900 && h.y() > 500 && h.y() < 2_600, "still in the zone: " + h);
    }

    static void targets(Sim sim, Integer... npcs) {
        orbit.protocol.gen.PetLocatorGearInitializationCommand c = new orbit.protocol.gen.PetLocatorGearInitializationCommand();
        c.locatorType = new orbit.protocol.gen.PetGearTypeModule();
        c.possibleTargetValues = new java.util.ArrayList<>(java.util.List.of(npcs));
        sim.world.apply(c, sim.now);
    }

    @Test
    void theBehemothsBoxesByItsSpawnArePickedUpWhileWaitingWhateverTheirType() throws Exception {
        // yellow dots where the behemoth was are boxes, and they were not collected
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "behebox";
        box.boxType = "MINDFIRE_BEHEMOTH_BOX_2"; // not in the config's list
        box.x = 6_950;
        box.y = 5_050;
        sim.world.apply(box, sim.now);
        sim.run(m::tick, 15_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest),
                "the box by the spawn is collected, its type not in the list");
    }

    @Test
    void aFarSpawnBoxIsFlownToNotGivenUpOnTheWay() throws Exception {
        // live 2026-11-14, 1-BL: boxes 6 000 from the portal, the 15 s ran out on the way three times
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true}"), 307, 1_000, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "behebox";
        box.boxType = "MINDFIRE_BEHEMOTH_BOX_2";
        box.x = 6_950;
        box.y = 5_050;
        sim.world.apply(box, sim.now);
        sim.run(m::tick, 40_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest),
                "~6 000 away, 15 s at 400: still taken");
    }

    @Test
    void aPirateBootyByTheSpawnIsLeft() throws Exception {
        // live 2026-11-14, 1-BL: a PIRATE_BOOTY by the spawn, keys spent on it
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "booty";
        box.boxType = "PIRATE_BOOTY";
        box.x = 6_950;
        box.y = 5_050;
        sim.world.apply(box, sim.now);
        sim.run(m::tick, 15_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest),
                "not the behemoth's, not in the config's list: left");
    }

    @Test
    void anOffenderOfOurOwnCompanyMovesTheShipAsideToo() throws Exception {
        // anyone at all can be an offender: one who attacked the ship, whatever his company
        Sim sim = new Sim(with(config(300), "{\"trainStyle\": \"v2\"}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        com.fasterxml.jackson.databind.JsonNode s = sim.ctx.config().get().moduleSettings("behemoth");
        int[] p = {5_200, 5_000};
        double radius = Math.max(300, sim.ctx.config().get().flee().avoidRadius());
        orbit.protocol.gen.ShipCreateCommand c = new orbit.protocol.gen.ShipCreateCommand();
        c.userId = 901;
        c.userName = "Own";
        c.factionId = 3; // ours
        c.x = (int) (5_200 + radius - 500);
        c.y = 5_000;
        sim.world.apply(c, sim.now);
        assertEquals(p[0], m.dodge(s, sim.world.snapshot(sim.now), p)[0], "our company, never shot at us: stays");
        sim.ctx.stats().offenders.set(Set.of(901));
        int[] to = m.dodge(s, sim.world.snapshot(sim.now), p);
        assertTrue(Math.hypot(to[0] - c.x, to[1] - c.y) > radius, "an offender: out of his circle");
    }

    @Test
    void theStepAsideKeepsTheMarginAndWhereTheEnemyFliesTo() throws Exception {
        // out of the circle by 100–200 (near the behemoth), away from a train coming at the ship
        Sim sim = new Sim(with(config(300), "{\"trainStyle\": \"v2\", \"dodgeMargin\": 150}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        com.fasterxml.jackson.databind.JsonNode s = sim.ctx.config().get().moduleSettings("behemoth");
        int[] p = {5_200, 5_000};
        double radius = Math.max(300, sim.ctx.config().get().flee().avoidRadius());
        // a player east of the point flying west, straight at it
        orbit.protocol.gen.ShipCreateCommand c = new orbit.protocol.gen.ShipCreateCommand();
        c.userId = 920;
        c.userName = "Train";
        c.factionId = 1;
        c.x = (int) (5_200 + radius + 400);
        c.y = 5_000;
        sim.world.apply(c, sim.now);
        orbit.protocol.gen.MoveCommand mv = new orbit.protocol.gen.MoveCommand();
        mv.userId = 920;
        mv.x = 2_000;
        mv.y = 5_000;
        mv.timeToTarget = 20_000;
        sim.world.apply(mv, sim.now);
        int[] to = m.dodge(s, sim.world.snapshot(sim.now), p);
        var e = sim.world.snapshot(sim.now).ships().get(920);
        assertTrue(e.moving(), "the enemy flies");
        double ahead = Math.hypot(to[0] - (e.x() - BehemothModule.LEAD), to[1] - e.y());
        assertTrue(ahead > radius + 150, "out of where he will be, with the margin: " + (int) ahead);
        assertTrue(Math.hypot(to[0] - e.x(), to[1] - e.y()) > radius + 150, "and of where he is");
    }

    @Test
    void inAnOffendersCircleOnTheWayTheShipBacksAwayThenGoesOnToThePoint() throws Exception {
        // no flying round: move the opposite way, and once out of the circle run to the point, and so on all the time
        Sim sim = new Sim(with(config(300), "{\"trainStyle\": \"v2\", \"dodgeMargin\": 150}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        com.fasterxml.jackson.databind.JsonNode s = sim.ctx.config().get().moduleSettings("behemoth");
        int[] point = {9_000, 5_000};
        double r = Math.max(300, sim.ctx.config().get().flee().avoidRadius()) + 150;
        orbit.protocol.gen.ShipCreateCommand c = new orbit.protocol.gen.ShipCreateCommand();
        c.userId = 930;
        c.userName = "Hunter";
        c.factionId = 3; // any company
        c.x = 5_800; // east of the ship, between it and the point
        c.y = 5_000;
        sim.world.apply(c, sim.now);
        assertEquals(point[0], m.around(s, sim.world.snapshot(sim.now), point)[0], "not an offender: on to the point");
        sim.ctx.stats().offenders.set(Set.of(930));
        int[] back = m.around(s, sim.world.snapshot(sim.now), point);
        assertTrue(back[0] < 5_200 && Math.hypot(back[0] - 5_800, back[1] - 5_000) > r,
                "inside his circle: away from him (west), past its edge: " + back[0] + "/" + back[1]);
        orbit.protocol.gen.MoveCommand far = new orbit.protocol.gen.MoveCommand();
        far.userId = 930;
        far.x = 5_800;
        far.y = 9_000;
        far.timeToTarget = 1;
        sim.world.apply(far, sim.now);
        sim.now += 2_000 * Sim.MS;
        assertEquals(point[0], m.around(s, sim.world.snapshot(sim.now), point)[0], "out of his circle: on to the point");
    }

    @Test
    void backingAwayInTheOpenGoesStraightAwayFromTheOffender() {
        int[] p = BehemothModule.backAway(5_000, 5_000, 6_000, 5_000, 1_700, java.util.List.of(new double[] {6_000, 5_000}),
                1_500, 21_000, 13_100, 0);
        assertEquals(4_300, p[0], 2, "straight west, 1 700 from him");
        assertEquals(5_000, p[1], 2);
        assertEquals(0, p[2], "no turn");
    }

    @Test
    void backingAwayIntoTheEdgeSlidesAlongItInstead() {
        // the ship near the west edge, the offender comes from the east: straight away is past the edge
        java.util.List<double[]> him = java.util.List.of(new double[] {1_500, 6_000});
        int[] p = BehemothModule.backAway(800, 6_000, 1_500, 6_000, 1_700, him, 1_500, 21_000, 13_100, 0);
        assertTrue(p[0] >= BehemothModule.EDGE_KEEP, "kept off the edge: " + p[0] + "/" + p[1]);
        assertTrue(Math.hypot(p[0] - 1_500, p[1] - 6_000) >= 1_500, "out of his circle");
        assertTrue(p[2] != 0, "turned to a side");
        int stepped = 6_000 + (p[1] > 6_000 ? 100 : -100); // a step towards the chosen point
        int[] again = BehemothModule.backAway(800, stepped, 1_500, 6_000, 1_700, him, 1_500, 21_000, 13_100, p[2]);
        assertEquals(p[2], again[2], "the same side next time: no swinging");
    }

    @Test
    void cornerWithoutAWayOutAllowsTheEdgeItselfAndKeepsTheMostRoom() {
        // a tiny map: no point 500 inside it is out of the circle; the edge is allowed, the farthest from him wins
        java.util.List<double[]> him = java.util.List.of(new double[] {1_500, 1_500});
        int[] p = BehemothModule.backAway(1_000, 1_000, 1_500, 1_500, 3_000, him, 2_800, 2_500, 2_500, 0);
        assertTrue(p[0] >= 0 && p[1] >= 0 && p[0] <= 2_500 && p[1] <= 2_500, "inside the map: " + p[0] + "/" + p[1]);
        assertTrue(Math.hypot(p[0] - 1_500, p[1] - 1_500) >= 1_400, "as far from him as the map lets: " + p[0] + "/" + p[1]);
    }

    @Test
    void theRollbackStyleIgnoresOffendersOfOurCompanyAndDoesNotBackAway() throws Exception {
        // both behaviours kept, "v1" = as the restore point best-2026-11-20
        Sim sim = new Sim(with(config(300), "{\"dodgeMargin\": 150}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        com.fasterxml.jackson.databind.JsonNode s = sim.ctx.config().get().moduleSettings("behemoth");
        assertFalse(BehemothModule.newStyle(s));
        double radius = Math.max(300, sim.ctx.config().get().flee().avoidRadius());
        orbit.protocol.gen.ShipCreateCommand c = new orbit.protocol.gen.ShipCreateCommand();
        c.userId = 940;
        c.userName = "Own";
        c.factionId = 3; // ours
        c.x = (int) (5_200 + radius - 500);
        c.y = 5_000;
        sim.world.apply(c, sim.now);
        sim.ctx.stats().offenders.set(Set.of(940));
        int[] p = {5_200, 5_000};
        assertEquals(p[0], m.dodge(s, sim.world.snapshot(sim.now), p)[0], "an offender of our company: stays, as before");
        int[] point = {9_000, 5_000};
        assertEquals(point[0], m.around(s, sim.world.snapshot(sim.now), point)[0], "no backing away: on to the point");
    }

    @Test
    void theStepAsideGoesAsFarAsTheConfigLets() throws Exception {
        // the step aside was capped at 1 200, now configurable, up to the corner
        Sim sim = new Sim(with(config(300), "{\"trainStyle\": \"v2\", \"dodgeMax\": 2400}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        com.fasterxml.jackson.databind.JsonNode s = sim.ctx.config().get().moduleSettings("behemoth");
        int[] p = {5_200, 5_000};
        double radius = Math.max(300, sim.ctx.config().get().flee().avoidRadius());
        // enemies round the point on every side but one far off: out of all their circles only beyond 1 200
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            enemy(sim, 910 + i, "E" + i, (int) (5_200 + 600 * Math.cos(a)), (int) (5_000 + 600 * Math.sin(a)));
        }
        int[] to = m.dodge(s, sim.world.snapshot(sim.now), p);
        double far = Math.hypot(to[0] - p[0], to[1] - p[1]);
        assertTrue(far > BehemothModule.DODGE_MAX && far <= 2_401, "beyond the old 1 200, within 2 400: " + (int) far);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            assertTrue(Math.hypot(to[0] - (5_200 + 600 * Math.cos(a)), to[1] - (5_000 + 600 * Math.sin(a))) > radius
                    || far >= 2_100, "out of the circles where it can");
        }
    }

    @Test
    void enemiesByTheWaitPointMoveTheShipAsideAndBack() throws Exception {
        // move not far from the zone and not nearer the offenders; once they leave, back nearer the point
        Sim sim = new Sim(config(300), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        com.fasterxml.jackson.databind.JsonNode s = sim.ctx.config().get().moduleSettings("behemoth");
        int[] p = {5_200, 5_000};
        double radius = Math.max(300, sim.ctx.config().get().flee().avoidRadius());
        enemy(sim, 900, "Near", (int) (5_200 + radius - 500), 5_000);
        int[] to = m.dodge(s, sim.world.snapshot(sim.now), p);
        assertTrue(Math.hypot(to[0] - (5_200 + radius - 500), to[1] - 5_000) > radius,
                "out of its reach " + radius + ": " + to[0] + "/" + to[1]);
        assertTrue(Math.hypot(to[0] - p[0], to[1] - p[1]) <= BehemothModule.DODGE_MAX, "near the wait point");
        orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
        gone.userId = 900;
        sim.world.apply(gone, sim.now);
        int[] back = m.dodge(s, sim.world.snapshot(sim.now), p);
        assertEquals(p[0], back[0], "gone: back to the point");
        assertEquals(p[1], back[1]);
    }

    @Test
    void aBoxByTheBehemothIsPickedUpInItsFightWhileTheLasersStayOnIt() throws Exception {
        // in the behemoth's fight the boxes already there are picked up
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true}"), 307, 6_500, 5_000);
        sim.lasers("ammunition_laser_a-bl");
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.npc(77, BEHEMOTH, 6_900, 5_000);
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "behebox";
        box.boxType = "MINDFIRE_BEHEMOTH_BOX_2";
        box.x = 7_200;
        box.y = 5_300;
        sim.world.apply(box, sim.now);
        sim.run(m::tick, 8_000);
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest),
                "the box by the behemoth is taken in the fight");
        assertTrue(sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.ShipSelectRequest s && s.targetId == 77),
                "the behemoth stays the target");
    }

    @Test
    void inV2AnEarlierBoxIsPickedUpInTheFightEvenWithATrainByTheBehemoth() throws Exception {
        // live 2026-12-04, 3-BL 11:55: «strangers 10 — standing on the other side», the box at 46/39 left till after the fight
        for (String style : new String[] {"v2", "v1", "v2 off"}) {
            Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"avoidEnemyOrbit\": true, \"trainStyle\": \""
                    + style.substring(0, 2) + "\", \"fightBoxesCrowd\": " + !style.endsWith("off") + "}"), 308, 8_000, 5_700);
            sim.lasers("ammunition_laser_a-bl");
            BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
            m.workingMap();
            sim.npc(77, BEHEMOTH, 8_000, 5_000);
            for (int i = 0; i < 3; i++) {
                enemy(sim, 900 + i, "Train" + i, 7_000, 4_900 + i * 100);
            }
            orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
            box.hash = "behebox";
            box.boxType = "MINDFIRE_BEHEMOTH_BOX_2";
            box.x = 7_700;
            box.y = 5_100;
            sim.world.apply(box, sim.now);
            sim.run(m::tick, 10_000);
            boolean taken = sim.sent.stream().anyMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest);
            if (style.equals("v2")) {
                assertTrue(taken, "v2: the box taken in the fight, the train notwithstanding: " + m.status());
                assertTrue(sim.sent.stream().anyMatch(p -> p instanceof ShipSelectRequest s && s.targetId == 77),
                        "the behemoth stays the target");
            } else {
                assertTrue(!taken, style + ": the far side first, the box after the fight");
            }
        }
    }

    @Test
    void aWindowBeforeTheNextBehemothIsUsedForAnotherMapsBoxes() throws Exception {
        // a free window is used to fly round and collect boxes
        Sim sim = new Sim(with(config(30), "{\"arriveOnTime\": true, \"trainMode\": true, \"respawnSeconds\": 915}"),
                308, 4_700, 3_900);
        SpawnMemory mem = SpawnMemory.inMemory();
        long now = System.currentTimeMillis();
        mem.killed(306, 19_400, 5_800, now + 10 * 60_000 - 915_000); // 1-BL due in 10 min
        mem.killed(307, 6_900, 5_000, now + 14 * 60_000 - 915_000);
        mem.killed(308, 4_700, 3_900, now + 13 * 60_000 - 915_000);
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "behebox";
        box.boxType = "MINDFIRE_BEHEMOTH_BOX_2";
        box.x = 4_800;
        box.y = 4_000;
        sim.world.apply(box, sim.now);
        sim.run(m::tick, 1_000); // 3-BL's boxes seen
        orbit.protocol.gen.RemoveCollectableCommand gone = new orbit.protocol.gen.RemoveCollectableCommand();
        gone.hash = "behebox";
        sim.world.apply(gone, sim.now);
        arrive(sim, 307, 5_200, 5_000); // on 2-BL, 3-BL's boxes remembered
        sim.run(m::tick, 3_000);
        assertEquals(308, m.workingMap(), "10 min before 1-BL's behemoth: off to 3-BL's boxes first");
    }

    @Test
    void noSpawnBoxWhileEnemiesStandByIt() throws Exception {
        // live 2026-11-14, 2-BL 16:09: the train by the spawn killed the ship that went for a box
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true}"), 307, 5_200, 5_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "behebox";
        box.boxType = "MINDFIRE_BEHEMOTH_BOX_2";
        box.x = 6_950;
        box.y = 5_050;
        sim.world.apply(box, sim.now);
        enemy(sim, 900, "Train", 7_300, 5_400);
        sim.run(m::tick, 15_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest),
                "an enemy by the boxes: the ship stays at its wait");
    }

    @Test
    void noSpawnBoxRunWhenTheBehemothIsDueWithinAMinute() throws Exception {
        Sim sim = new Sim(with(config(300), "{\"trainMode\": true, \"respawnSeconds\": 915}"), 307, 5_200, 5_000);
        SpawnMemory mem = SpawnMemory.inMemory();
        mem.killed(307, 6_900, 5_000, System.currentTimeMillis() - 915_000 + 30_000); // due in 30 s
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        orbit.protocol.gen.AddBoxCommand box = new orbit.protocol.gen.AddBoxCommand();
        box.hash = "behebox";
        box.boxType = "SOME_UNLISTED_BOX";
        box.x = 6_950;
        box.y = 5_050;
        sim.world.apply(box, sim.now);
        sim.run(m::tick, 10_000);
        assertTrue(sim.sent.stream().noneMatch(p -> p instanceof orbit.protocol.gen.CollectBoxRequest),
                "its behemoth in 30 s: the ship stays at its wait");
    }

    @Test
    void outOfSightButStillListedIsNoDeath() throws Exception {
        // live 2026-11-14, 2-BL 13:42: gone from view 1 300 away, taken for dead, the ship waited for a box and
        // left while it lived 15 s more
        Sim sim = new Sim(with(config(30), "{\"useLocator\": true, \"trainMode\": true}"), 307, 5_200, 5_000);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 3_000);
        targets(sim, 175, BehemothModule.BEHEMOTH_NPC);
        sim.npc(77, BEHEMOTH, 6_900, 5_000);
        sim.run(m::tick, 500);
        orbit.protocol.gen.ShipRemoveCommand gone = new orbit.protocol.gen.ShipRemoveCommand();
        gone.userId = 77;
        sim.world.apply(gone, sim.now); // out of view, no destruction
        sim.run(m::tick, 2_000);
        assertTrue(!m.status().contains("box"), "listed still: no box wait, " + m.status());
        assertEquals(307, m.workingMap(), "and the map is kept");
        assertTrue(mem.spawns(307).stream().noneMatch(k -> k.lastKill() > 0), "no death written");
        targets(sim, 175);
        sim.run(m::tick, 1_000);
        assertTrue(mem.spawns(307).stream().anyMatch(k -> k.lastKill() > 0), "gone from the list: dead");
    }

    @Test
    void theBehemothMissingFromTheLocatorsListSendsTheShipOn() throws Exception {
        // if it cannot even be chosen in the locator, it is not on the map
        Sim sim = new Sim(with(config(30), "{\"useLocator\": true, \"locatorList\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 3_000);
        targets(sim, 175, 176);
        sim.run(m::tick, 2_000);
        assertEquals(308, m.workingMap(), "the list just came: read after a few seconds on the map");
        sim.run(m::tick, 2_000);
        assertTrue(m.workingMap() != 308, "not in the list: on at once");
    }

    @Test
    void theBehemothInTheLocatorsListKeepsTheShipWaiting() throws Exception {
        Sim sim = new Sim(with(config(8), "{\"useLocator\": true, \"locatorList\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 3_000);
        targets(sim, 175, BehemothModule.BEHEMOTH_NPC, 176);
        sim.run(m::tick, 30_000);
        assertEquals(308, m.workingMap(), "listed: it is on the map, the wait goes on");
    }

    @Test
    void aWaitPointAmongEnemiesIsLeftForAFreeOne() throws Exception {
        // live 2026-11-13, 2-BL: "no path to 87/42, going straight" between two trains; then the ship stood
        // still off the point; a free point away from them is flown to instead
        Sim sim = new Sim(with(config(300), "{\"avoidEnemies\": true, \"freeSide\": true}"), 308, 12_000, 8_000);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        sim.ctx.nav().setAvoidedPlayers(m::avoidCircles);
        m.workingMap();
        enemy(sim, 900, "Camper", 5_800, 2_700);
        sim.run(m::tick, 40_000);
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 5_800, h.y() - 2_700) > 1_900, "kept off the enemy: " + h);
        assertTrue(m.status().startsWith("Waiting for the Behemoth"), "waiting at a point: " + m.status());
    }

    @Test
    void theFirstMapIsWaitedOnUntilTheFirstBehemoth() throws Exception {
        // stay on the very first map until its behemoth comes, then go round the maps
        Sim sim = new Sim(with(config(30), "{\"waitFirst\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 5 * 60_000);
        assertEquals(308, m.workingMap(), "5 min, none yet: still here");
        sim.npc(77, BEHEMOTH, 4_700, 3_900);
        sim.run(m::tick, 2_000);
        orbit.protocol.gen.ShipDestroyedCommand d = new orbit.protocol.gen.ShipDestroyedCommand();
        d.destroyedUserId = 77;
        sim.world.apply(d, sim.now);
        sim.run(m::tick, 60_000);
        assertTrue(m.workingMap() != 308, "it came and died: on round the maps");
    }

    @Test
    void timersThatFoundNothingForAWhileAreForgottenAndEachMapIsWaitedOnAgain() throws Exception {
        // timers learned, then something changed and no behemoth is found for a while: wait on each map until it comes,
        // on all three maps; a night before: 01:00–07:44 "no behemoth", on and on
        Sim sim = new Sim(with(config(30), "{\"relearnTimers\": true, \"relearnMinutes\": 10}"), 308, 5_700, 2_600);
        SpawnMemory memory = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, memory);
        long wall = m.wallMs();
        for (int map : BehemothModule.BL_MAPS) {
            memory.killed(map, 4_700, 3_900, wall - 5 * 60_000); // timers known: due in ~10 min, wrong as it turns out
        }
        m.workingMap();
        sim.run(m::tick, 11 * 60_000);
        assertTrue(memory.spawns(308).isEmpty() || BehemothModule.BL_MAPS.stream().allMatch(x -> m.dueAt(x, m.wallMs()) == 0),
                "10 min with none: the timers forgotten");
        int here = m.workingMap();
        sim.run(m::tick, 8 * 60_000);
        assertEquals(here, m.workingMap(), "waited on the map, not off after ~2 min");
    }

    @Test
    void aTimerThatDidNotComeTrueWhileTheShipWaitedIsForgottenNotRolledOn() throws Exception {
        // a reference behemoth cycle's «post_zero_unknown»; a night of 2026-11-14/15: rolled on, early each time, 7 h of none
        Sim sim = new Sim(with(config(30), "{\"arriveOnTime\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        mem.killed(308, 4_700, 3_900, m.wallMs() + 30_000 - 900_000); // due in 30 s
        m.workingMap();
        sim.run(m::tick, 3 * 60_000);
        assertEquals(0, m.dueAt(308, m.wallMs()), "it did not come: unknown");
    }

    @Test
    void comingAfterItWasDueKeepsTheTimerAsKilledByOthers() throws Exception {
        // live 2026-11-16, 3-BL: 40 s late, a train had killed it — the right timer was forgotten
        Sim sim = new Sim(config(30), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long due = m.wallMs() - 40_000;
        mem.killed(308, 4_700, 3_900, due - 900_000); // due 40 s before the ship came
        m.workingMap();
        sim.run(m::tick, 3 * 60_000);
        long next = m.dueAt(308, m.wallMs());
        assertTrue(Math.abs(next - (due + 900_000)) < 2_000, "a respawn on from when it was due: " + (next - due));
    }

    @Test
    void aTimerThatDidNotComeTrueLeavesTheShipWaitingThereWhenUnknownMapsAreWaitedOn() throws Exception {
        // the ship left and the timer there went wrong: what then
        Sim sim = new Sim(with(config(30), "{\"waitUnknown\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        mem.killed(308, 4_700, 3_900, m.wallMs() + 30_000 - 900_000); // due in 30 s
        m.workingMap();
        sim.run(m::tick, 3 * 60_000);
        assertEquals(0, m.dueAt(308, m.wallMs()), "it did not come: unknown");
        sim.run(m::tick, 3 * 60_000);
        assertEquals(308, m.workingMap(), "unknown now: waited on here till it comes");
    }

    @Test
    void moreThanThreeUnwatchedRespawnsLeaveTheTimerUnknown() throws Exception {
        // a reference behemoth cycle's «stale_dropped … limit=3»
        Sim sim = new Sim(with(config(30), "{\"arriveOnTime\": true}"), 306, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        long wall = m.wallMs();
        mem.killed(307, 6_900, 5_000, wall - 2 * 900_000 - 100_000); // two unseen: still a guess
        mem.killed(308, 4_700, 3_900, wall - 5 * 900_000 - 100_000); // five unseen: nothing
        assertTrue(m.dueAt(307, wall) > wall);
        assertEquals(0, m.dueAt(308, wall));
    }

    @Test
    void theFirstMapIsLeftAfterARespawnWithNone() throws Exception {
        Sim sim = new Sim(with(config(30), "{\"waitFirst\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        sim.run(m::tick, 16 * 60_000);
        assertEquals(308, m.workingMap(), "within a respawn and the spare");
        sim.run(m::tick, 2 * 60_000);
        assertTrue(m.workingMap() != 308, "none for 17 min: on");
    }

    @Test
    void theLocatorsFlickerDoesNotTurnTheShipBack() throws Exception {
        // live 2026-11-13, 2-BL: a point, "nothing" 9 s later, the point again — the ship turned back each time
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 6_000);
        locator(sim, 15_000, 9_000);
        sim.run(m::tick, 2_000);
        locator(sim, -1, -1);
        sim.run(m::tick, 3_000);
        assertTrue(m.status().contains("locator"), "still after the behemoth: " + m.status());
        assertEquals(15_000, (int) sim.ctx.nav().destination().x());
        sim.run(m::tick, 10_000);
        assertTrue(!m.status().contains("by the locator"), "no point for over 10 s: given up, " + m.status());
    }

    @Test
    void theBehemothLeavingTheLocatorsListIsTakenAsItsDeath() throws Exception {
        // a reference behemoth cycle times the respawn from the locator losing it; live 2026-11-13: 178 listed 23:58:18, gone 23:59:15
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 7_000);
        targets(sim, 178, 175);
        sim.run(m::tick, 2_000);
        targets(sim, 175);
        sim.run(m::tick, 2_000);
        long due = m.dueAt(308, m.wallMs()) - m.wallMs();
        assertTrue(due > 13 * 60_000 && due < 16 * 60_000, "the next in about 15 min: " + due);
    }

    @Test
    void aBehemothFoundGoneLaterDiedSoonAfterItWasLastListed() throws Exception {
        // live 2026-11-14: gone 00:19:18, noticed 00:21:30 — the timer was two minutes late
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 7_000);
        targets(sim, 178, 175);
        sim.run(m::tick, 2_000);
        sim.run(() -> { }, 120_000); // no ticks meanwhile: dead or away
        targets(sim, 175);
        sim.run(m::tick, 1_000);
        long due = m.dueAt(308, m.wallMs()) - m.wallMs();
        assertTrue(due < 13 * 60_000 + 15_000, "dead about two minutes ago: " + due);
    }

    @Test
    void aTrainWaitingAtTheSpawnIsNoKillWhileTheLocatorsListHasNotHadIt() throws Exception {
        // live 2026-11-13, 2-BL: 13 by the spawn 20 s, 178 never in the list — a false kill
        Sim sim = new Sim(with(config(300), "{\"trainTimer\": true, \"useLocator\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 3_000);
        targets(sim, 175, 176);
        for (int i = 0; i < 4; i++) {
            enemy(sim, 900 + i, "Train" + i, 4_700 + i * 100, 3_900);
        }
        sim.run(m::tick, 30_000);
        assertEquals(0, m.dueAt(308, m.wallMs()), "no kill taken: the train waits for it");
    }

    @Test
    void aTrainLeavingThroughAPortalIsFollowedAfterAWhile() throws Exception {
        // the ship did not follow the train, which went there because the behemoth was about to appear
        Sim sim = new Sim(with(config(300), "{\"followTrain\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        var portal = sim.ctx.maps().portals(308).stream().filter(q -> q.toId() == 307).findFirst().orElseThrow();
        sim.run(m::tick, 6_000);
        for (int i = 0; i < 4; i++) {
            enemy(sim, 900 + i, "Train" + i, portal.x() + 100 * i, portal.y());
        }
        sim.run(m::tick, 2_000);
        for (int i = 0; i < 4; i++) {
            orbit.protocol.gen.ShipRemoveCommand r = new orbit.protocol.gen.ShipRemoveCommand();
            r.userId = 900 + i;
            sim.world.apply(r, sim.now);
            sim.run(m::tick, 1_000);
        }
        assertEquals(308, m.workingMap(), "not on their heels");
        sim.run(m::tick, 25_000);
        assertEquals(307, m.workingMap(), "after them to 2-BL");
    }

    @Test
    void whileTheBehemothIsListedTheShipKeepsGoingToItThroughTheTrain() throws Exception {
        // live 2026-11-14, 2-BL: 4 600 away, the 10 s grace ran out, the ship turned back while it was alive
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true, \"avoidEnemies\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        sim.ctx.nav().setAvoidedPlayers(m::avoidCircles);
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 7_000);
        targets(sim, 178, 175);
        enemy(sim, 900, "Train", 15_000, 9_500);
        locator(sim, 15_000, 9_000);
        sim.run(m::tick, 1_000);
        locator(sim, -1, -1);
        sim.run(m::tick, 35_000);
        assertTrue(m.avoidCircles().isEmpty(), "no circles on the way to it");
        var h = sim.hero();
        assertTrue(Math.hypot(h.x() - 15_000, h.y() - 9_000) < 1_000, "at it, 35 s later: " + h);
    }

    @Test
    void aBehemothComingHereWhileHoldingForAnotherMapIsGoneFor() throws Exception {
        // live 2026-11-14, 3-BL: listed while holding for 1-BL, not gone for
        Sim sim = new Sim(with(config(30), "{\"useLocator\": true, \"arriveOnTime\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        mem.killed(306, 19_400, 5_800, System.currentTimeMillis() - 12 * 60_000); // 1-BL in 3 min
        mem.killed(308, 4_700, 3_900, System.currentTimeMillis()); // here in 15 min by the clock
        mem.killed(307, 6_900, 5_000, System.currentTimeMillis()); // 2-BL too
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 8_000);
        assertTrue(m.status().startsWith("Waiting to depart"), m.status());
        targets(sim, 178, 175);
        locator(sim, 15_000, 9_000);
        sim.run(m::tick, 1_000);
        assertTrue(m.status().contains("locator"), "after the one here: " + m.status());
    }

    @Test
    void aTrainIsNotFollowedToAMapWhoseBehemothIsFarByItsTimer() throws Exception {
        // live 2026-11-14: off after a train to 3-BL, its behemoth dead 2 min before
        Sim sim = new Sim(with(config(300), "{\"followTrain\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        mem.killed(307, 6_900, 5_000, System.currentTimeMillis()); // 2-BL in 15 min
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        var portal = sim.ctx.maps().portals(308).stream().filter(q -> q.toId() == 307).findFirst().orElseThrow();
        sim.run(m::tick, 6_000);
        for (int i = 0; i < 4; i++) {
            enemy(sim, 900 + i, "Train" + i, portal.x() + 100 * i, portal.y());
        }
        sim.run(m::tick, 2_000);
        for (int i = 0; i < 4; i++) {
            orbit.protocol.gen.ShipRemoveCommand r = new orbit.protocol.gen.ShipRemoveCommand();
            r.userId = 900 + i;
            sim.world.apply(r, sim.now);
            sim.run(m::tick, 1_000);
        }
        sim.run(m::tick, 25_000);
        assertEquals(308, m.workingMap(), "2-BL's behemoth is 15 min off: not after them");
    }

    @Test
    void aDeathDatedBeforeItsLastSightingStillGivesTheTimer() throws Exception {
        // live 2026-11-14: timed from its coming, the death was before the last sighting — no timer
        SpawnMemory mem = SpawnMemory.inMemory();
        long now = System.currentTimeMillis();
        mem.seen(307, 6_900, 5_000, now - 60_000);
        mem.seen(307, 6_900, 5_000, now - 30_000);
        mem.killed(307, 6_900, 5_000, now - 60_000);
        assertEquals(now - 60_000 + 900_000, mem.spawns(307).getFirst().expectedAt(900_000));
    }

    @Test
    void onTheWayToTheBehemothTheGroundIsHeldAgainstTheTrain() throws Exception {
        // live 2026-11-14, 2-BL: the escape from the train round it took the ship away, 3 400 → 5 400 in 5 s
        Sim sim = new Sim(with(config(300), "{\"useLocator\": true, \"trainMode\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        locatorPet(sim);
        m.workingMap();
        sim.run(m::tick, 7_000);
        assertTrue(!m.holdsGround(), "waiting: the offenders' circles as usual");
        targets(sim, 178, 175);
        locator(sim, 15_000, 9_000);
        sim.run(m::tick, 1_000);
        assertTrue(m.holdsGround(), "on the way to the behemoth: held");
    }

    @Test
    void beforeTheBehemothTheShipWaitsAsNearItsSpawnAsTheEnemiesLet() throws Exception {
        // not right by it but as near as the attacking ships let, and wait there
        Sim sim = new Sim(with(config(300), "{\"closeBeforeSeconds\": 45, \"trainMode\": true}"), 308, 5_700, 2_600);
        SpawnMemory mem = SpawnMemory.inMemory();
        mem.killed(308, 4_700, 3_900, System.currentTimeMillis() - 15 * 60_000 + 40_000); // due in 40 s
        BehemothModule m = new BehemothModule(sim.ctx, mem);
        m.workingMap();
        enemy(sim, 900, "Camper", 4_700, 4_500); // south of the spawn
        sim.run(m::tick, 20_000);
        var h = sim.hero();
        double fromSpawn = Math.hypot(h.x() - 4_700, h.y() - 3_900);
        double fromEnemy = Math.hypot(h.x() - 4_700, h.y() - 4_500);
        assertTrue(fromSpawn < 1_400, "near the spawn: " + (int) fromSpawn + " " + h);
        assertTrue(fromEnemy >= 1_000, "not on the enemy: " + (int) fromEnemy);
        assertTrue(m.holdsGround(), "the ground held there");
    }

    @Test
    void theShipLearnsWhereTheEnemiesGoAndWaitsWhereTheyAreLeast() throws Exception {
        // find the ideal point to wait for the behemoth where the trains do not hit the ship
        Sim sim = new Sim(with(config(300), "{\"learnSafeSpot\": true, \"awayFromPortals\": true}"), 308, 5_700, 2_600);
        BehemothModule m = new BehemothModule(sim.ctx, SpawnMemory.inMemory());
        m.workingMap();
        // a zone so the walls count as known; then enemies keep to the east of the spawn for a long while
        orbit.protocol.gen.MapAddPOICommand z = new orbit.protocol.gen.MapAddPOICommand();
        z.poiId = "wall";
        z.poiType = new orbit.protocol.gen.POITypeModule();
        z.poiType.typeValue = (short) orbit.protocol.gen.POITypeModule.POITYPE_NO_ACCESS;
        z.shape = (short) orbit.protocol.gen.MapAddPOICommand.SHAPETYPE_CIRCLE;
        z.shapeCoordinates = java.util.List.of(20_000, 12_500, 300);
        z.active = true;
        sim.world.apply(z, sim.now);
        for (int i = 0; i < 5; i++) {
            enemy(sim, 900 + i, "Camper" + i, 6_700 + i * 100, 3_900);
        }
        sim.run(m::tick, 200_000);
        for (int i = 0; i < 5; i++) {
            orbit.protocol.gen.ShipRemoveCommand r = new orbit.protocol.gen.ShipRemoveCommand();
            r.userId = 900 + i;
            sim.world.apply(r, sim.now);
        }
        sim.run(m::tick, 70_000);
        var h = sim.hero();
        assertTrue(h.x() < 4_700, "waits west of the spawn, away from where they kept: " + h);
    }
}
