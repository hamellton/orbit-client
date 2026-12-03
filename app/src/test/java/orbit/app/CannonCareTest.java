package orbit.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @Test
    void aNewNidhoggGoesIntoBothConfigs() {
        var p = CannonCare.plan(ships(item(77, "equipment_weapon_cannon_c-nidhogg", 0)), equipment(5, List.of(), List.of()));
        assertEquals(77, (long) p.best().itemid);
        assertEquals(List.of(1, 2), p.missing());
        assertFalse(p.otherInSlot());

        var half = CannonCare.plan(ships(item(77, "equipment_weapon_cannon_c-nidhogg", 5)), equipment(5, List.of(77), List.of()));
        assertEquals(List.of(2), half.missing(), "config 1 has it already");

        var both = CannonCare.plan(ships(item(77, "equipment_weapon_cannon_c-nidhogg", 5)), equipment(5, List.of(77), List.of(77)));
        assertTrue(both.missing().isEmpty());
    }

    @Test
    void theBestFreeOneIsTakenAndOneOnAnotherShipIsLeft() {
        var p = CannonCare.plan(ships(item(1, "equipment_weapon_cannon_c-nidhogg", 0),
                item(2, "equipment_weapon_cannon_uc-nidhogg", 0), item(3, "equipment_weapon_cannon_r-nidhogg", 9)),
                equipment(5, List.of(), List.of()));
        assertEquals(2, (long) p.best().itemid, "UC beats C; the R one is fitted on hangar 9");
        assertNull(CannonCare.plan(ships(item(3, "equipment_weapon_cannon_r-nidhogg", 9)), equipment(5, List.of(), List.of()))
                .best());
    }

    @Test
    void aWorseNidhoggInTheSlotIsNotSwapped() {
        var p = CannonCare.plan(ships(item(1, "equipment_weapon_cannon_c-nidhogg", 5), item(2, "equipment_weapon_cannon_uc-nidhogg", 0)),
                equipment(5, List.of(1), List.of()));
        assertEquals(2, (long) p.best().itemid);
        assertEquals(List.of(2), p.missing());
        assertTrue(p.otherInSlot(), "config 1 holds the C one: left for later");
    }

    @Test
    void ofTwoAlikeTheFittedOneStays() {
        var p = CannonCare.plan(ships(item(8, "equipment_weapon_cannon_c-nidhogg", 0), item(7, "equipment_weapon_cannon_c-nidhogg", 5)),
                equipment(5, List.of(7), List.of(7)));
        assertEquals(7, (long) p.best().itemid, "the second C one lies free; the fitted one is kept");
        assertTrue(p.missing().isEmpty());
        assertFalse(p.otherInSlot());
    }

    @Test
    void aNidhoggOnTheShipFlownIsFoundToGoBackAndShipsMatchWithOrWithoutPrefix() {
        // st4 2026-12-03: the UC-Nidhogg fitted on the Nostromo (hangar 20) in both configs, a Helios beside it
        var ships = ships(item(5, "equipment_weapon_cannon_uc-nidhogg", 20), item(6, "equipment_weapon_cannon_c-helios", 20));
        var off = CannonCare.fittedNidhoggs(ships, equipment(20, List.of(5, 6), List.of(5)));
        assertEquals(java.util.Map.of(1, List.of(5L), 2, List.of(5L)), off, "only the Nidhogg, not the Helios");
        assertTrue(CannonCare.fittedNidhoggs(ships, equipment(20, List.of(6), List.of())).isEmpty());
        assertTrue(CannonCare.sameShip("ship_g-bastion", "g-bastion"));
        assertTrue(CannonCare.sameShip("ship_g-bastion", "ship_g-bastion"));
        assertFalse(CannonCare.sameShip("ship_nostromo", "ship_g-bastion"));
        assertFalse(CannonCare.sameShip(null, "ship_g-bastion"));
    }
}
