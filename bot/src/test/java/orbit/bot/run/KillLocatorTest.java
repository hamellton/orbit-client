package orbit.bot.run;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Set;
import orbit.bot.mod.KillModule;
import orbit.config.BotConfig;
import orbit.config.Json;
import orbit.protocol.gen.PetGearLocatorUpdate;
import orbit.protocol.gen.PetGearSelectCommand;
import orbit.protocol.gen.PetGearTypeModule;
import orbit.protocol.gen.PetHeroActivationCommand;
import org.junit.jupiter.api.Test;

/** The invokes' locator (live 2026-11-17 on the test machine, account 7). */
class KillLocatorTest {

    static final String INVOKE = "\\\\ Invoke XVI //";
    static final String IMPULSE = "\\\\ Impulse II //";

    static BotConfig config(boolean dropAll) throws Exception {
        return BotConfig.empty()
                .withLoot(new BotConfig.Loot("ammunition_laser_lcb-10", null, 0, 0, null, true, 0, null, false, false, null))
                .withNpcs(Map.of(
                        INVOKE, new BotConfig.NpcRule(500, -10000, true, Set.of("PET_LOCATOR"), Set.of(), null),
                        IMPULSE, new BotConfig.NpcRule(560, 0, true, Set.of(), Set.of(), null)))
                .withPet(new BotConfig.Pet(true, "ENEMY_LOCATOR"))
                .withModuleSettings("kill", Json.MAPPER.readTree("{\"dropForHigher\": " + dropAll + "}"));
    }

    static void petLocating(Sim sim) {
        PetHeroActivationCommand pet = new PetHeroActivationCommand();
        pet.petId = 55;
        pet.ownerId = 1;
        pet.x = 10_000;
        pet.y = 6_000;
        sim.world.apply(pet, sim.now);
        PetGearSelectCommand gear = new PetGearSelectCommand();
        gear.gearType = new PetGearTypeModule();
        gear.gearType.typeValue = (short) PetGearTypeModule.PETGEARTYPE_ENEMY_LOCATOR;
        sim.world.apply(gear, sim.now);
    }

    @Test
    void theLocatorKeepsLookingForTheInvokeWhileOneIsFought() throws Exception {
        // dropped while one was in sight: the pet took the config's mode, still "searching Cubikon", blind for the fight and ~5 s
        Sim sim = new Sim(config(false), 307, 10_000, 6_000);
        KillModule m = new KillModule(sim.ctx, true, false);
        sim.npc(7, INVOKE, 10_400, 6_000);
        assertEquals(177, m.petLocator(), "the invoke's number, one in sight or not");
    }

    @Test
    void withDropForHigherTheLocatorsInvokeTakesTheShipOffAnImpulse() throws Exception {
        Sim sim = new Sim(config(true), 307, 10_000, 6_000);
        petLocating(sim);
        KillModule m = new KillModule(sim.ctx, true, false);
        sim.npc(8, IMPULSE, 10_400, 6_000);
        sim.run(m::tick, 2_000);
        PetGearLocatorUpdate point = new PetGearLocatorUpdate();
        point.x = 16_000;
        point.y = 9_000;
        sim.world.apply(point, sim.now);
        sim.run(m::tick, 500);
        var d = sim.ctx.nav().destination();
        assertTrue(Math.hypot(d.x() - 16_000, d.y() - 9_000) < 300, "off to the locator's invoke: " + d);
    }

    @Test
    void anInvokeIsTakenThoughAnotherPlayerIsNearerToIt() throws Exception {
        // its reward goes by the damage: "someone nearer gets it first" kept the ship off it until it was within 700
        BotConfig c = BotConfig.empty()
                .withLoot(new BotConfig.Loot("ammunition_laser_lcb-10", null, 0, 0, null, true, 0, null, false, false, null))
                .withNpcs(Map.of(INVOKE, new BotConfig.NpcRule(500, -10000, true, Set.of("IGNORE_OWNERSHIP", "IGNORE_ATTACKED"),
                        Set.of(), null), "-=[ Plain ]=-", new BotConfig.NpcRule(500, 0, true, Set.of(), Set.of(), null)));
        for (String npc : new String[] {INVOKE, "-=[ Plain ]=-"}) {
            Sim sim = new Sim(c, 307, 10_000, 6_000);
            KillModule m = new KillModule(sim.ctx, true, false);
            sim.npc(7, npc, 11_500, 6_000);
            orbit.protocol.gen.ShipCreateCommand p = new orbit.protocol.gen.ShipCreateCommand();
            p.userId = 50;
            p.userName = "AstraBot";
            p.x = 11_800;
            p.y = 6_000;
            sim.world.apply(p, sim.now);
            sim.run(m::tick, 1_500);
            if (npc.equals(INVOKE)) {
                assertEquals(7, sim.hero().selected(), "the invoke selected from 1 500 away");
            } else {
                assertTrue(sim.hero().selected() != 7, "a plain NPC the other player is nearer to is left to him");
            }
        }
    }

    private static void listed(Sim sim, Integer... npcs) {
        orbit.protocol.gen.PetLocatorGearInitializationCommand l = new orbit.protocol.gen.PetLocatorGearInitializationCommand();
        l.possibleTargetValues = java.util.List.of(npcs);
        sim.world.apply(l, sim.now);
    }

    private static void point(Sim sim, int x, int y) {
        PetGearLocatorUpdate p = new PetGearLocatorUpdate();
        p.x = x;
        p.y = y;
        sim.world.apply(p, sim.now);
    }

    @Test
    void aNewInvokeNearTheEmptyPlaceOfTheLastIsFlownTo() throws Exception {
        // live 2026-11-20 on gb2: the point of the invoke just killed was marked empty; a new one near it 29 s later was
        // left alone for the rest of the mark's 60 s and somebody else killed it
        Sim sim = new Sim(config(false), 307, 10_000, 6_000);
        petLocating(sim);
        KillModule m = new KillModule(sim.ctx, true, false);
        listed(sim, 175, 177);
        sim.run(m::tick, 2_000);
        point(sim, 10_100, 6_000); // the dead one's place, where the ship is
        sim.run(m::tick, 500);
        listed(sim, 175); // gone from the map's list
        sim.run(m::tick, 20_000);
        listed(sim, 175, 177); // a new one came
        sim.run(m::tick, 500);
        point(sim, 10_500, 6_200); // near the old place, out of sight beyond it? still within the empty mark's 600
        sim.ctx.nav().moveTo(20_000, 12_000, false); // roaming off meanwhile
        sim.run(m::tick, 300);
        var d = sim.ctx.nav().destination();
        assertTrue(Math.hypot(d.x() - 10_500, d.y() - 6_200) < 300, "to the new invoke: " + d);
    }
}
