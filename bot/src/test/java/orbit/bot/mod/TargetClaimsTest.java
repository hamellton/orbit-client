package orbit.bot.mod;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class TargetClaimsTest {

    @AfterEach
    void clean() {
        TargetClaims.clearAll();
        MDC.remove("account");
    }

    @Test
    void anotherAccountsTargetIsLeftAloneTillItLetsGo() {
        MDC.put("account", "a1");
        TargetClaims.claim(19, 77);
        assertFalse(TargetClaims.claimedByOther(19, 77), "its own target");
        MDC.put("account", "a2");
        assertTrue(TargetClaims.claimedByOther(19, 77), "a1 fights it");
        assertFalse(TargetClaims.claimedByOther(20, 77), "the same id on another map is another NPC");
        TargetClaims.release(19, 77);
        assertTrue(TargetClaims.claimedByOther(19, 77), "only a1 lets its own claim go");
        MDC.put("account", "a1");
        TargetClaims.release(19, 77);
        MDC.put("account", "a2");
        assertFalse(TargetClaims.claimedByOther(19, 77), "free again");
    }
}
