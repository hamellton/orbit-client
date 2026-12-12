package orbit.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The accounts' shared settings file: many accounts of one program read and change it at once. */
class AccountSettingsFileTest {

    @Test
    void noAccountsChangeIsLostWhenAllWriteAtOnce(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("accounts.json");
        int n = 12;
        try (var pool = Executors.newFixedThreadPool(n)) {
            List<Future<?>> all = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                String name = "a" + i;
                all.add(pool.submit(() -> {
                    for (int k = 0; k <= 20; k++) {
                        String config = "c" + k;
                        AccountSettings.update(f, s -> s.with(name, s.account(name).withConfig(config)));
                        assertEquals(config, AccountSettings.load(f).account(name).config());
                    }
                    return null;
                }));
            }
            for (Future<?> x : all) {
                x.get();
            }
        }
        assertEquals(n, AccountSettings.load(f).accounts().size());
        AccountSettings.load(f).accounts().values().forEach(e -> assertEquals("c20", e.config()));
    }

    @Test
    void nothingIsWrittenWithoutAChange(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("accounts.json");
        AccountSettings.update(f, s -> s);
        assertFalse(Files.exists(f));
    }

    @Test
    void aFileHeldByAnotherProgramIsTriedAgain() throws Exception {
        int[] tries = {0};
        AccountSettings.replace(() -> {
            if (++tries[0] < 4) {
                throw new AccessDeniedException("accounts.json");
            }
        });
        assertEquals(4, tries[0]);
        tries[0] = 0;
        assertThrows(AccessDeniedException.class, () -> AccountSettings.replace(() -> {
            tries[0]++;
            throw new AccessDeniedException("accounts.json");
        }));
        assertEquals(AccountSettings.REPLACE_TRIES, tries[0], "then it is said");
    }
}
