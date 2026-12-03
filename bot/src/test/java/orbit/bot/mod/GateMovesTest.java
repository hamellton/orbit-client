package orbit.bot.mod;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import orbit.config.BotConfig;
import org.junit.jupiter.api.Test;

/** The gate's own moves of the reference bot's settings: follow radius, no corner, drag to the centre (docs/EBG.md). */
class GateMovesTest {

    @Test
    void theNamedNpcsGetTheFlagsOnlyWhileOn() throws Exception {
        var s = new ObjectMapper().readTree("""
                {"follow": {"on": true, "radius": 450, "npcs": ["uberkristallon", "attend ix"]},
                 "noCorner": {"on": true, "margin": 1500, "npcs": ["sibelonit"]}}""");
        assertEquals(Set.of(BotConfig.NpcFlag.FOLLOW.name()), GateModule.moveFlags(s, "attend ix"));
        assertEquals(Set.of(BotConfig.NpcFlag.NO_CORNER.name()), GateModule.moveFlags(s, "sibelonit"));
        assertTrue(GateModule.moveFlags(s, "abide i").isEmpty());
        var off = new ObjectMapper().readTree("""
                {"follow": {"on": false, "npcs": ["uberkristallon"]}}""");
        assertTrue(GateModule.moveFlags(off, "uberkristallon").isEmpty(), "off: nothing");
        assertTrue(GateModule.moveFlags(new ObjectMapper().readTree("{}"), "uberkristallon").isEmpty(), "missing: nothing");
    }

    @Test
    void aListWithGatesWorksInThoseGatesOnly() throws Exception {
        var s = new ObjectMapper().readTree("""
                {"follow": {"on": true, "radius": 100, "gates": ["gamma"], "npcs": ["sibelon"]}}""");
        assertEquals(Set.of(BotConfig.NpcFlag.FOLLOW.name()), GateModule.moveFlags(s, "sibelon", "gamma"));
        assertTrue(GateModule.moveFlags(s, "sibelon", "alpha").isEmpty(), "not in α");
        assertTrue(GateModule.moveFlags(s, "sibelon").isEmpty(), "no gate known: not listed");
    }

    @Test
    void nearTheEdgeTheShipGoesRoundToTheSideFacingTheCentreAndStays() {
        // the ship east of the target (angle 0), the centre straight north of it (π/2): a step at a time towards it
        assertEquals(0.3, Attacker.cornerAngle(0, Math.PI / 2, 0.3), 1e-9);
        assertEquals(-0.3, Attacker.cornerAngle(0, -Math.PI / 2, 0.3), 1e-9, "the shorter way round");
        assertEquals(Math.PI / 2, Attacker.cornerAngle(Math.PI / 2 - 0.1, Math.PI / 2, 0.3), 1e-9, "there: it stays");
        // 3.0 and −3.0 lie 0.28 apart across ±π, not 6.0: within a step — straight there
        assertEquals(-3.0, Attacker.cornerAngle(3.0, -3.0, 0.3), 1e-9, "across ±π the short way");
    }

    @Test
    void theEdgeDistanceIsTheNearestSide() {
        assertEquals(200, Attacker.edgeDistance(200, 6_000, 21_000, 13_100));
        assertEquals(100, Attacker.edgeDistance(10_000, 13_000, 21_000, 13_100));
        assertEquals(6_000, Attacker.edgeDistance(10_000, 6_000, 21_000, 13_100));
    }
}
