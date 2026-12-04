package orbit.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BoxCheckTextTest {

    @Test
    void everyKindOfTaskReadsPlainly() {
        assertEquals("CHECK: collect 3 black boxes of 5, left 40 s",
                new WorldSnapshot.BoxCheck(0, 3, 40, 0, 0, 400, 5, 3, 0).text(0));
        assertEquals("CHECK: collect 1 black box of 5, left 30 s",
                new WorldSnapshot.BoxCheck(0, 1, 40, 0, 0, 400, 5, 3, 0).text(10_000_000_000L));
        assertEquals("CHECK: collect all black boxes (5), left 40 s",
                new WorldSnapshot.BoxCheck(1, 0, 40, 0, 0, 400, 5, 3, 0).text(0));
        assertEquals("CHECK: collect 2 red boxes of 3, left 0 s",
                new WorldSnapshot.BoxCheck(2, 2, 40, 0, 0, 400, 5, 3, 0).text(99_000_000_000L));
        assertEquals("CHECK: collect all red boxes (3)",
                new WorldSnapshot.BoxCheck(3, 0, 0, 0, 0, 400, 5, 3, 0).text(0));
    }
}
