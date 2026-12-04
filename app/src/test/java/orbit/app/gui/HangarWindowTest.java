package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import orbit.protocol.gen.InventoryItemModule;
import orbit.protocol.gen.InventoryItemUpdatedCommand;
import orbit.world.World;
import org.junit.jupiter.api.Test;

/** The hangar window's tabs. */
class HangarWindowTest {

    @Test
    void theResourcesTabLeavesOutAmmunitionThatHasItsOwnTabs() {
        World world = new World();
        item(world, "resource_collectable_rinusk", 70);
        item(world, "ammunition_mine_acm-01", 40);
        item(world, "ammunition_rocket_plt-2026", 500);
        item(world, "ammunition_laser_rsb-75", 900);
        assertEquals(1, HangarWindow.resources(world.snapshot(0)).size(),
                List.copyOf(HangarWindow.resources(world.snapshot(0)).keySet()).toString());
    }

    private static void item(World world, String id, long amount) {
        InventoryItemModule i = new InventoryItemModule();
        i.lootId = id;
        i.amount = amount;
        InventoryItemUpdatedCommand u = new InventoryItemUpdatedCommand();
        u.item = i;
        world.apply(u, 0);
    }
}
