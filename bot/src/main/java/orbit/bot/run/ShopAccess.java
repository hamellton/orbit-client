package orbit.bot.run;

import java.io.IOException;
import java.util.Map;

/** The account's shop as the bot needs it (the app wires the website shop in). */
public interface ShopAccess {

    /** @param price per unit; {@code maxAmount} per purchase (0 = no limit known) */
    record Offer(String item, double price, boolean uridium, int maxAmount) {
    }

    /** Ammunition and rocket offers by item id. */
    Map<String, Offer> offers() throws IOException;

    /** Booster offers by code ({@code DMG-B01}); {@code item} is what {@link #buy} takes. */
    default Map<String, Offer> boosterOffers() throws IOException {
        return Map.of();
    }

    /** An offer the shop sells only so many of a day: {@code dailyMax} (0 — the shop names no limit), {@code dailyLeft} today. */
    record Daily(Offer offer, int dailyMax, int dailyLeft) {
    }

    /** Fiesta's Galaxy Coupon as the shop sells it to this account now; {@code null} when it does not. */
    default Daily galaxyCoupon() throws IOException {
        return null;
    }

    /** Buys; returns the shop's answer. {@link IOException} when it refused or failed. */
    String buy(String item, int amount) throws IOException;
}
