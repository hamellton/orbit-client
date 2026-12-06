package orbit.app;

import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One line an hour for the whole program (docs/PLAN.md «Нагрузка программы»): the heap in use, what Java took from the
 * system and its ceiling — to tell a leak (the used part keeps growing) from a heap that only grew because nothing caps
 * it (2026-12-06: 1.8 GB on the Windows laptop with no -Xmx, the ceiling a quarter of 32 GB). Asked by every account's
 * hourly thread each second; the first one in a new clock hour writes it, the rest only read a number.
 */
final class MemoryReport {

    private static final Logger LOG = LoggerFactory.getLogger(MemoryReport.class);
    private static final AtomicLong HOUR = new AtomicLong(-1);

    private MemoryReport() {
    }

    static void tick(long nowMs) {
        long hour = nowMs / 3_600_000L;
        long last = HOUR.get();
        if (last == hour || !HOUR.compareAndSet(last, hour)) {
            return;
        }
        if (last < 0) {
            return; // the first hour starts the count, the line comes on the clock
        }
        long mb = 1024L * 1024L;
        Runtime rt = Runtime.getRuntime();
        long committed = rt.totalMemory();
        LOG.info(FORMAT, (committed - rt.freeMemory()) / mb, committed / mb, rt.maxMemory() / mb, Thread.activeCount());
    }

    static final String FORMAT = "Program memory: heap in use {} MB, taken from the system {} MB, ceiling {} MB; threads {}";
}
