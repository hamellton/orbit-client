package orbit.secrets;

import java.io.Console;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Where the vault's master password comes from: the environment (headless runs) or the console. */
public final class MasterPassword {

    public static final String ENV = "ORBIT_MASTER_PASSWORD";

    private MasterPassword() {
    }

    /**
     * Opens the vault: one without a master password at once, else with the password from {@link #obtain} (asked
     * twice when the file is new).
     */
    public static Vault open(Path file) throws VaultException {
        Vault open = Vault.openWithoutPassword(file);
        if (open != null) {
            return open;
        }
        char[] master = obtain(!Files.exists(file));
        try {
            return Vault.open(file, master);
        } finally {
            Arrays.fill(master, '\0');
        }
    }

    /**
     * Returns the master password from {@value #ENV}, or asks for it in the console.
     *
     * @param confirm ask twice (when creating a new vault)
     */
    public static char[] obtain(boolean confirm) throws VaultException {
        String env = System.getenv(ENV);
        if (env != null && !env.isEmpty()) {
            SecretMask.register(env);
            return env.toCharArray();
        }
        Console console = System.console();
        if (console == null) {
            throw new VaultException("No console to enter the master password. Run it from a terminal "
                    + "or set the variable " + ENV + ".");
        }
        char[] first = console.readPassword("Vault master password: ");
        if (first == null || first.length == 0) {
            throw new VaultException("No master password entered.");
        }
        if (confirm) {
            char[] second = console.readPassword("Repeat the master password: ");
            boolean same = Arrays.equals(first, second);
            if (second != null) {
                Arrays.fill(second, '\0');
            }
            if (!same) {
                Arrays.fill(first, '\0');
                throw new VaultException("The passwords do not match.");
            }
        }
        SecretMask.register(new String(first));
        return first;
    }
}
