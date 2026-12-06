package orbit.app.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VaultDialogTest {

    static final Path VAULT = Path.of("local", "vault.bin");

    @Test
    void aStartFromTheBinFolderFindsTheProgramsOwnFolder(@TempDir Path dir) throws Exception {
        // the test machine layout: orbit-0.1.0/{bin,lib,local/vault.bin}; the launcher clicked inside bin
        Path home = dir.resolve("orbit-0.1.0");
        Files.createDirectories(home.resolve("bin"));
        Files.createDirectories(home.resolve("lib"));
        Files.createDirectories(home.resolve("local"));
        Files.writeString(home.resolve(VAULT), "x");
        assertEquals(home, VaultDialog.misplaced(VAULT, home.resolve("bin")));
        assertNull(VaultDialog.misplaced(VAULT, home), "the right folder: nothing to say");
    }

    @Test
    void theWindowsLayoutTwoLevelsUpAndAFirstStartFromBin(@TempDir Path dir) throws Exception {
        // C:\orbit\{local\vault.bin, app\bin, app\lib}
        Path root = dir.resolve("orbit");
        Files.createDirectories(root.resolve("app").resolve("bin"));
        Files.createDirectories(root.resolve("app").resolve("lib"));
        Files.createDirectories(root.resolve("local"));
        Files.writeString(root.resolve(VAULT), "x");
        assertEquals(root, VaultDialog.misplaced(VAULT, root.resolve("app").resolve("bin")));
        Files.delete(root.resolve(VAULT));
        assertEquals(root.resolve("app"), VaultDialog.misplaced(VAULT, root.resolve("app").resolve("bin")),
                "no vault anywhere yet, but started inside bin beside lib: not there either");
        assertNull(VaultDialog.misplaced(VAULT, root), "a first start in the right folder makes its vault");
    }
}
