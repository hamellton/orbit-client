package orbit.app;

import orbit.protocol.Packet;
import orbit.protocol.gen.CannonAttackCommand;
import orbit.protocol.gen.HangarShipEquipmentCommand;
import orbit.protocol.gen.HangarShipMoveItemsCommand;
import orbit.protocol.gen.HangarShipsCommand;

/**
 * The game's own hangar answers (the client's «Warp Controls» window: cannons, refractors — docs/CANNONS.md §7), kept as
 * they came, with the world's clock: the ships with the inventory, the equipment of the active ship per config, the answer
 * to the last move; and the shots of our particle cannon ({@code CannonAttackCommand} from the hero).
 */
final class GameHangar {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger("orbit.app.GameHangar");

    record Seen<T>(T packet, long nanos) {
    }

    private volatile Seen<HangarShipsCommand> ships;
    private volatile Seen<HangarShipEquipmentCommand> equipment;
    private volatile Seen<HangarShipMoveItemsCommand> moved;
    private final java.util.concurrent.atomic.AtomicInteger cannonShots = new java.util.concurrent.atomic.AtomicInteger();
    private final java.util.concurrent.atomic.AtomicInteger cannonHits = new java.util.concurrent.atomic.AtomicInteger();

    void onPacket(Packet p, long nanos, int heroId) {
        switch (p) {
            case HangarShipsCommand c -> ships = new Seen<>(c, nanos);
            case HangarShipEquipmentCommand c -> equipment = new Seen<>(c, nanos);
            case HangarShipMoveItemsCommand c -> moved = new Seen<>(c, nanos);
            case CannonAttackCommand c when heroId != 0 && c.attackerId == heroId -> {
                int n = cannonShots.incrementAndGet();
                if (c.hit) {
                    cannonHits.incrementAndGet();
                }
                if (n == 1 || n % 25 == 0) {
                    LOG.info("Пушка: выстрел {} по серверу (попаданий {}, тип пушки {})", n, cannonHits.get(), c.cannonType);
                }
            }
            default -> {
            }
        }
    }

    Seen<HangarShipsCommand> ships() {
        return ships;
    }

    Seen<HangarShipEquipmentCommand> equipment() {
        return equipment;
    }

    Seen<HangarShipMoveItemsCommand> moved() {
        return moved;
    }

    /** Our cannon's shots and hits since the program started. */
    int cannonShots() {
        return cannonShots.get();
    }

    int cannonHits() {
        return cannonHits.get();
    }
}
