package orbit.game;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import orbit.protocol.gen.MoveRequest;
import org.junit.jupiter.api.Test;

/** A frozen session: a real move the server never answers with the ship's position. */
class MoveWatchTest {

    static final long S = 1_000_000_000L;

    static MoveRequest move(int fromX, int fromY, int toX, int toY) {
        MoveRequest m = new MoveRequest();
        m.positionX = fromX;
        m.positionY = fromY;
        m.targetX = toX;
        m.targetY = toY;
        return m;
    }

    @Test
    void anAnsweredMoveIsNoFreeze() {
        GameConnection.MoveWatch w = new GameConnection.MoveWatch();
        w.sent(move(17_494, 11_320, 18_499, 11_500), 100 * S);
        w.answered(); // the position came a second later, as always in a healthy session
        assertFalse(w.frozen(200 * S));
    }

    @Test
    void aRealMoveUnansweredForTwelveSecondsIsAFreezeAndTheNextOnlyAfterTheGap() {
        GameConnection.MoveWatch w = new GameConnection.MoveWatch();
        w.sent(move(18_499, 11_509, 17_350, 11_509), 100 * S);
        w.sent(move(17_447, 11_501, 18_512, 11_508), 102 * S); // the clock runs from the first unanswered one
        assertFalse(w.frozen(111 * S), "11 s: the official client's worst gap is 2.2 s, the bot's 5.8 s, still waiting");
        assertTrue(w.frozen(112 * S), "12 s with no position: frozen");
        assertFalse(w.frozen(113 * S), "once per freeze");
        w.sent(move(18_540, 11_520, 17_376, 11_298), 120 * S); // the new connection, frozen again
        assertFalse(w.frozen(135 * S), "not again within 30 s of the last reconnect");
        assertTrue(w.frozen(142 * S));
    }

    @Test
    void aClickOnTheShipsOwnSpotIsNotCounted() {
        GameConnection.MoveWatch w = new GameConnection.MoveWatch();
        w.sent(move(1_996, 1_991, 1_997, 1_991), 100 * S); // a recording: 47 s with no position after such a click
        assertFalse(w.frozen(200 * S));
    }
}
