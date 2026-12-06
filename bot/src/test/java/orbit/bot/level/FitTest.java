package orbit.bot.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Which items go where in configs 1 and 2 (invented hangar views). */
class FitTest {

    static final String LF1 = "equipment_weapon_laser_lf-1";
    static final String SLL2 = "equipment_weapon_laser_sll-02";
    static final String LF3 = "equipment_weapon_laser_lf-3";
    static final String G79 = "equipment_generator_speed_g3n-7900";
    static final String G69 = "equipment_generator_speed_g3n-6900";
    static final String SHIELD = "equipment_generator_shield_sg3n-a02";

    static SiteHangars.HangarInfo view(List<SiteHangars.Owned> items, Map<String, List<String>> c1, Map<String, List<String>> c2) {
        return new SiteHangars.HangarInfo(Map.of(), Map.of(), 0, "", items, Map.of(1, c1, 2, c2));
    }

    static SiteHangars.Owned own(String id, String loot, int hangar) {
        return new SiteHangars.Owned(id, loot, hangar);
    }

    @Test
    void freeSlotsTakeTheBestSparesInBothConfigs() {
        var h = view(List.of(own("11", LF1, 7), own("12", SLL2, 0), own("13", LF3, 0), own("99", SLL2, 8)),
                Map.of("lasers", List.of("11")), Map.of("lasers", List.of()));
        List<FitPlanner.Move> m = FitPlanner.plan(h, 7, Map.of("lasers", 2), LevelPlan.bundled());
        // the best two owned here: LF-3 and the scalpel (the one fitted in hangar 8 is not ours to take)
        assertEquals(List.of("remove equipment_weapon_laser_lf-1 (11) from config 1 lasers",
                "equip equipment_weapon_laser_lf-3 (13) to config 1 lasers",
                "equip equipment_weapon_laser_sll-02 (12) to config 1 lasers",
                "equip equipment_weapon_laser_lf-3 (13) to config 2 lasers",
                "equip equipment_weapon_laser_sll-02 (12) to config 2 lasers"),
                m.stream().map(FitPlanner.Move::describe).toList());
    }

    @Test
    void aFreeSlotNeedsNothingTakenOut() {
        var h = view(List.of(own("11", LF1, 7), own("12", SLL2, 0)), Map.of("lasers", List.of("11")),
                Map.of("lasers", List.of("11")));
        List<FitPlanner.Move> m = FitPlanner.plan(h, 7, Map.of("lasers", 4), LevelPlan.bundled());
        assertEquals(2, m.size(), m.toString());
        assertTrue(m.stream().allMatch(FitPlanner.Move::toShip), "four slots, two items: both in, nothing out");
    }

    @Test
    void enginesReplaceAShieldAndWorseEngines() {
        var h = view(List.of(own("21", SHIELD, 7), own("22", G69, 7), own("23", G79, 0), own("24", G79, 0)),
                Map.of("generators", List.of("21", "22")), Map.of("generators", List.of("21", "22")));
        List<FitPlanner.Move> m = FitPlanner.plan(h, 7, Map.of("generators", 2), LevelPlan.bundled());
        List<String> c1 = m.stream().filter(x -> x.config() == 1).map(FitPlanner.Move::describe).toList();
        assertEquals(List.of("remove equipment_generator_shield_sg3n-a02 (21) from config 1 generators",
                "remove equipment_generator_speed_g3n-6900 (22) from config 1 generators",
                "equip equipment_generator_speed_g3n-7900 (23) to config 1 generators",
                "equip equipment_generator_speed_g3n-7900 (24) to config 1 generators"), c1);
    }

    @Test
    void allInPlaceMeansNoMoves() {
        var h = view(List.of(own("13", LF3, 7)), Map.of("lasers", List.of("13")), Map.of("lasers", List.of("13")));
        assertTrue(FitPlanner.plan(h, 7, Map.of("lasers", 1), LevelPlan.bundled()).isEmpty());
    }

    @Test
    void theRealNewAccountIsInPlace() throws Exception {
        String hangar = """
                {"data":{"map":{"lootIds":["equipment_weapon_laser_lf-1","equipment_generator_speed_g3n-7900"]},
                 "ret":{"items":[{"I":"1","L":0,"EQH":"5"},{"I":"2","L":1,"EQH":"5"},{"I":"3","L":1,"EQH":"5"}],
                  "hangars":{"0":{"hangarID":"5","general":{"drones":[]},"config":{
                    "1":{"ship":{"EQ":{"lasers":["1"],"generators":["2","3"]}}},
                    "2":{"ship":{"EQ":{"lasers":["1"],"generators":["2","3"]}}}}}}}}}
                """;
        var h = SiteHangars.hangar(orbit.config.Json.MAPPER.readTree(hangar), 5);
        assertEquals(List.of(new SiteHangars.Owned("1", LF1, 5), new SiteHangars.Owned("2", G79, 5),
                new SiteHangars.Owned("3", G79, 5)), h.items());
        assertTrue(FitPlanner.plan(h, 5, Map.of("lasers", 4, "generators", 6), LevelPlan.bundled()).isEmpty(),
                "a Liberator with one LF-1 and two engines has nothing better to fit");
    }

    @Test
    void aShieldFillsAGeneratorSlotOnlyWhileEnginesAreShort() {
        String b01 = "equipment_generator_shield_sg3n-b01";
        var h = view(List.of(own("21", G79, 7), own("22", G79, 7), own("23", b01, 0)),
                Map.of("generators", List.of("21", "22")), Map.of("generators", List.of("21", "22")));
        List<FitPlanner.Move> m = FitPlanner.plan(h, 7, Map.of("generators", 3), LevelPlan.bundled());
        assertEquals(List.of("equip equipment_generator_shield_sg3n-b01 (23) to config 1 generators",
                "equip equipment_generator_shield_sg3n-b01 (23) to config 2 generators"),
                m.stream().map(FitPlanner.Move::describe).toList(), "two engines for three slots: the shield takes the third");
        var more = view(List.of(own("21", G79, 7), own("22", G79, 7), own("23", b01, 7), own("24", G79, 0)),
                Map.of("generators", List.of("21", "22", "23")), Map.of("generators", List.of("21", "22", "23")));
        List<String> c1 = FitPlanner.plan(more, 7, Map.of("generators", 3), LevelPlan.bundled()).stream()
                .filter(x -> x.config() == 1).map(FitPlanner.Move::describe).toList();
        assertEquals(List.of("remove equipment_generator_shield_sg3n-b01 (23) from config 1 generators",
                "equip equipment_generator_speed_g3n-7900 (24) to config 1 generators"), c1, "an engine comes, the shield goes");
    }

    @Test
    void theSlotExtenderAddsItsNumberToTheExtras() {
        // live 2026-11-26: a G-Bastion with «extras Q 3» and SLE-02 took five extras out of the game; the item text says 4
        // places
        var fitted = Map.of(1, Map.of("extras", List.of("equipment_extra_cpu_sle-02", "equipment_extra_repbot_rep-2")));
        var h = new SiteHangars.HangarInfo(fitted, Map.of("equipment_extra_cpu_arol-x", 1), 0, "", List.of(), Map.of());
        assertEquals(7, SiteHangars.withExtender(Map.of("extras", 3, "lasers", 15), h).get("extras"), "SLE-02: 4 places");
        assertEquals(15, SiteHangars.withExtender(Map.of("extras", 3, "lasers", 15), h).get("lasers"));
        var none = new SiteHangars.HangarInfo(Map.of(), Map.of(), 0, "", List.of(), Map.of());
        assertEquals(3, SiteHangars.withExtender(Map.of("extras", 3), none).get("extras"), "no extender: as the site says");
    }

    @Test
    void theExtenderGetsAPlaceWhenTheShipsOwnAreFull() {
        // a G-Veteran's 3 own places all taken; the SLE-04 owned spare adds 10, but needs one of the 3 itself
        String rep4 = "equipment_extra_repbot_rep-4";
        String nc = "equipment_extra_cpu_nc-rrb-x";
        String rllb = "equipment_extra_cpu_rllb-x";
        String sle4 = "equipment_extra_cpu_sle-04";
        String jp = "equipment_extra_cpu_jp-01";
        var on = Map.of("extras", List.of("e1", "e2", "e3"));
        var h = view(List.of(own("e1", rep4, 7), own("e2", nc, 7), own("e3", rllb, 7), own("e4", sle4, 0), own("e5", jp, 0)),
                on, on);
        List<String> c1 = FitPlanner.plan(h, 7, Map.of("extras", 13), LevelPlan.bundled()).stream()
                .filter(x -> x.config() == 1).map(FitPlanner.Move::describe).toList();
        assertEquals(4, c1.size(), c1.toString());
        assertTrue(c1.get(0).startsWith("remove "), c1.toString());
        assertEquals("equip " + sle4 + " (e4) to config 1 extras", c1.get(1));
        String back = c1.get(0).substring("remove ".length(), c1.get(0).indexOf(')') + 1);
        assertEquals("equip " + back + " to config 1 extras", c1.get(3), "the one taken out goes back in last");
        // a free own place: nothing taken out, the extender still first
        var roomy = Map.of("extras", List.of("e1", "e2"));
        List<String> r = FitPlanner.plan(view(List.of(own("e1", rep4, 7), own("e2", nc, 7), own("e4", sle4, 0),
                own("e5", jp, 0)), roomy, roomy), 7, Map.of("extras", 13), LevelPlan.bundled()).stream()
                .filter(x -> x.config() == 1).map(FitPlanner.Move::describe).toList();
        assertEquals(List.of("equip " + sle4 + " (e4) to config 1 extras", "equip " + jp + " (e5) to config 1 extras"), r);
    }

    @Test
    void dronesTakeTheSpareLasersInConfigOneAndTheShieldsInConfigTwo() {
        String lf2 = "equipment_weapon_laser_lf-2";
        String b02 = "equipment_generator_shield_sg3n-b02";
        // the ship holds SLL-02 «s1» in both configs; spares: two LF-2, an LF-1, two B02; drone «d1» already holds the LF-1
        var h = view(List.of(own("s1", SLL2, 5), own("l1", lf2, 0), own("l2", lf2, 0), own("l3", LF1, 5),
                own("b1", b02, 0), own("b2", b02, 0)), Map.of("lasers", List.of("s1")), Map.of("lasers", List.of("s1")));
        var v = new SiteHangars.DroneView(List.of(new SiteHangars.Drone("d1", "drone_flax", 1),
                new SiteHangars.Drone("d2", "drone_flax", 1)), Map.of(1, Map.of("d1", List.of("l3"), "d2", List.of()),
                2, Map.of("d1", List.of(), "d2", List.of())));
        var moves = FitPlanner.drones(h, v, 5, LevelPlan.bundled());
        assertEquals(List.of(
                new FitPlanner.Move("l3", LF1, 1, false, "default", "d1"),
                new FitPlanner.Move("l1", lf2, 1, true, "default", "d1"),
                new FitPlanner.Move("l2", lf2, 1, true, "default", "d2"),
                new FitPlanner.Move("b1", b02, 2, true, "default", "d1"),
                new FitPlanner.Move("b2", b02, 2, true, "default", "d2")), moves);
        assertTrue(FitPlanner.drones(h, new SiteHangars.DroneView(List.of(), Map.of()), 5, LevelPlan.bundled()).isEmpty());
    }

    @Test
    void droneIdsComeFromTheConfigsAndIrisHasTwoPlaces() throws Exception {
        var root = new com.fasterxml.jackson.databind.ObjectMapper().readTree("""
                {"data": {"map": {"lootIds": ["drone_flax", "drone_iris"]}, "ret": {"hangars": [{"hangarID": 5,
                  "general": {"drones": [{"I": "11", "L": 0}, {"I": "12", "L": 1}]},
                  "config": {"1": {"drones": {"11": {"EQ": {"default": ["7"]}}, "12": {"EQ": {"default": []}}}}}}]}}}
                """);
        var v = SiteHangars.droneView(root, 5);
        assertEquals(List.of(new SiteHangars.Drone("11", "drone_flax", 1), new SiteHangars.Drone("12", "drone_iris", 2)),
                v.drones());
        assertEquals(List.of("7"), v.fitted().get(1).get("11"));
    }

    @Test
    void havocDesignsGoOntoTheDronesWithoutADesign() throws Exception {
        // d1 already has Havoc, d2 has none, d3 has another design; spares: two Havoc, «h0» listed on a drone's slotset
        var root = new com.fasterxml.jackson.databind.ObjectMapper().readTree("""
                {"data": {"map": {"lootIds": ["drone_iris"]}, "ret": {"hangars": [{"hangarID": 5,
                  "general": {"drones": [{"I": "d1", "L": 0, "DE": "drone_designs_havoc"}, {"I": "d2", "L": 0, "DE": ""},
                                         {"I": "d3", "L": 0, "DE": "drone_designs_hercules"}, {"I": "d4", "L": 0}]},
                  "config": {"1": {"drones": {"d1": {"EQ": {"default": [], "design": ["h0"]}}, "d2": {"EQ": {"default": []}},
                                              "d3": {"EQ": {"default": []}}, "d4": {"EQ": {"default": []}}}}}}]}}}
                """);
        var v = SiteHangars.droneView(root, 5);
        assertEquals("drone_designs_havoc", v.drones().get(0).design());
        var h = view(List.of(own("h0", FitPlanner.HAVOC, 0), own("h2", FitPlanner.HAVOC, 0), own("h1", FitPlanner.HAVOC, 0)),
                Map.of(), Map.of());
        assertEquals(List.of(new FitPlanner.Move("h1", FitPlanner.HAVOC, 1, true, "design", "d2"),
                new FitPlanner.Move("h2", FitPlanner.HAVOC, 1, true, "design", "d4")), FitPlanner.designs(h, v, 5),
                "one per drone without a design, the one on a drone left alone, another design kept");
        assertTrue(FitPlanner.designs(view(List.of(), Map.of(), Map.of()), v, 5).isEmpty(), "none to put");
    }
}
