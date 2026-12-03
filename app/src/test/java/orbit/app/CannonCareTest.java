package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import orbit.protocol.gen.HangarShipEquipmentCommand;
import orbit.protocol.gen.HangarShipEquipmentInventoryItem;
import orbit.protocol.gen.HangarShipEquipmentMsg;
import orbit.protocol.gen.HangarShipsCommand;
import orbit.protocol.gen.InventoryItemPack;
import org.junit.jupiter.api.Test;

class CannonCareTest {

    static HangarShipEquipmentInventoryItem item(long id, String loot, long hangar) {
        HangarShipEquipmentInventoryItem i = new HangarShipEquipmentInventoryItem();
        i.itemid = id;
        i.lootId = loot;
        i.hangarId = hangar;
        i.lootType = "weapon_cannon";
        return i;
    }

    static HangarShipsCommand ships(HangarShipEquipmentInventoryItem... items) {
        HangarShipsCommand c = new HangarShipsCommand();
        InventoryItemPack p = new InventoryItemPack();
        p.items = new ArrayList<>(List.of(items));
        c.items = new ArrayList<>(List.of(p));
        return c;
    }

    static HangarShipEquipmentCommand equipment(long hangar, List<Integer> config1, List<Integer> config2) {
        HangarShipEquipmentCommand e = new HangarShipEquipmentCommand();
        e.hangarId = hangar;
        for (List<Integer> cannons : List.of(config1, config2)) {
            HangarShipEquipmentMsg m = new HangarShipEquipmentMsg();
            m.cannon = new ArrayList<>(cannons);
            e.shipConfigs.add(m);
        }
        return e;
    }

    @Test
    void onlyPlainNidhoggCountsBestFirst() {
        assertEquals(6, CannonCare.rank("equipment_weapon_cannon_c-nidhogg"));
        assertEquals(0, CannonCare.rank("equipment_weapon_cannon_ul-nidhogg"));
        assertEquals(-1, CannonCare.rank("equipment_weapon_cannon_ul-nidhogg-goliath-plus"), "a design variant: not for starters");
        assertEquals(-1, CannonCare.rank("equipment_weapon_cannon_c-helios"));
        assertEquals(-1, CannonCare.rank("equipment_cannon_shield_mr-c01"));
    }

    static final String C = "equipment_weapon_cannon_c-nidhogg";
    static final String UC = "equipment_weapon_cannon_uc-nidhogg";
    static final String R = "equipment_weapon_cannon_r-nidhogg";

    static String show(List<CannonCare.Step> steps) {
        return steps.stream().map(s -> (s.on() ? "+" : "-") + s.item() + "@" + s.hangar() + "/" + s.config()).toList().toString();
    }

    @Test
    void aNewNidhoggGoesIntoBothConfigsOfTheMainShip() {
        var steps = CannonCare.steps(ships(item(77, C, 0)), equipment(5, List.of(), List.of()), List.of());
        assertEquals("[+77@5/1, +77@5/2]", show(steps));
        assertEquals("[+77@5/2]", show(CannonCare.steps(ships(item(77, C, 5)), equipment(5, List.of(77), List.of()), List.of())),
                "config 1 has it already");
        assertTrue(CannonCare.steps(ships(item(77, C, 5)), equipment(5, List.of(77), List.of(77)), List.of()).isEmpty());
        assertTrue(CannonCare.steps(ships(item(6, "equipment_weapon_cannon_c-helios", 0)), equipment(5, List.of(), List.of()),
                List.of()).isEmpty(), "no Nidhogg: nothing");
    }

    @Test
    void theBestWhereverItIsAndOfTwoAlikeTheOneOnTheMainShip() {
        var ships = ships(item(1, C, 0), item(2, UC, 0), item(3, R, 9));
        assertEquals(3, (long) CannonCare.best(ships, 5).itemid, "R beats UC and C, though on hangar 9");
        assertEquals(7, (long) CannonCare.best(ships(item(8, C, 0), item(7, C, 5)), 5).itemid, "the one on the main ship");
        assertEquals(8, (long) CannonCare.best(ships(item(8, C, 0), item(7, C, 9)), 5).itemid, "a free one before another ship's");
    }

    @Test
    void aWorseNidhoggOnTheMainShipGivesWay() {
        var steps = CannonCare.steps(ships(item(1, C, 5), item(2, UC, 0)), equipment(5, List.of(1), List.of(1)), List.of());
        assertEquals("[-1@5/1, -1@5/2, +2@5/1, +2@5/2]", show(steps));
    }

    @Test
    void ofTwoAlikeTheFittedOneStays() {
        assertTrue(CannonCare.steps(ships(item(8, C, 0), item(7, C, 5)), equipment(5, List.of(7), List.of(7)), List.of())
                .isEmpty(), "the second C one lies free; the fitted one is kept");
    }

    @Test
    void theNidhoggOnTheNostromoGoesToTheMainShip() {
        // st4 2026-12-03: the UC-Nidhogg on the Nostromo (hangar 20) in both configs, the main Goliath (5) without one
        var ships = ships(item(5, UC, 20), item(6, "equipment_weapon_cannon_c-helios", 20));
        var steps = CannonCare.steps(ships, equipment(5, List.of(), List.of()), List.of(equipment(20, List.of(5, 6), List.of(5))));
        assertEquals("[-5@20/1, -5@20/2, +5@5/1, +5@5/2]", show(steps), "off the Nostromo first, the Helios stays");
    }

    @Test
    void theBestOnTheOldGoliathMovesToTheNewAegis() {
        // the Aegis (hangar 5) became the main ship; the old Goliath (9) holds an R, the Aegis a C
        var ships = ships(item(1, C, 5), item(3, R, 9));
        var steps = CannonCare.steps(ships, equipment(5, List.of(1), List.of(1)), List.of(equipment(9, List.of(3), List.of(3))));
        assertEquals("[-3@9/1, -3@9/2, -1@5/1, -1@5/2, +3@5/1, +3@5/2]", show(steps));
    }

    @Test
    void shipsMatchWithOrWithoutPrefix() {
        assertTrue(CannonCare.sameShip("ship_g-bastion", "g-bastion"));
        assertTrue(CannonCare.sameShip("ship_g-bastion", "ship_g-bastion"));
        assertFalse(CannonCare.sameShip("ship_nostromo", "ship_g-bastion"));
        assertFalse(CannonCare.sameShip(null, "ship_g-bastion"));
    }
}
