package orbit.app.gui.deck;

import java.util.List;

/**
 * More of one account for Deck's big card (docs/DECK.md, stage 4), read by the manager from the account's own world
 * snapshot and session — the numbers its tab shows, nothing computed anew.
 *
 * @param inGame    logged in with a ship (else the bars are empty)
 * @param hp        the hull now, {@code -1} unknown
 * @param hpMax     the hull's maximum
 * @param shield    the shield now, {@code -1} unknown
 * @param shieldMax the shield's maximum
 * @param cargo     the cargo hold's used room, {@code -1} unknown
 * @param cargoMax  the cargo hold's room
 * @param shipConfig the ship's configuration in use (1 or 2), {@code 0} unknown
 * @param totals    rows «what · this session · per hour · the account's total»
 * @param ammo      rows «ammunition · how many», lasers then rockets
 * @param gates     rows «gate · parts · lives» of the gates being built or placed
 */
public record AccountDetails(boolean inGame, double hp, double hpMax, double shield, double shieldMax, int cargo,
                             int cargoMax, int shipConfig, List<List<String>> totals, List<List<String>> ammo,
                             List<List<String>> gates) {

    public static final AccountDetails NONE = new AccountDetails(false, -1, 0, -1, 0, -1, 0, 0, List.of(), List.of(),
            List.of());
}
