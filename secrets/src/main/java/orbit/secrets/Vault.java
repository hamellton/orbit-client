package orbit.secrets;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Encrypted local store of account credentials.
 *
 * <p>File layout: {@code "OVLT"}, version byte, PBKDF2 iteration count (int), 16-byte salt,
 * 12-byte GCM nonce, then AES-256-GCM ciphertext of a JSON object {@code name → Account}. The
 * header is authenticated as additional data. Every save uses a fresh nonce and is written to a
 * temporary file first, then moved over the old one.
 *
 * <p>A vault may have no master password: it is then encrypted with a fixed internal one
 * ({@link #openWithoutPassword}), opens without asking and can be given a password again at any time
 * ({@link #setPassword}). The file format stays the same either way.
 *
 * <p>Thread-safe: several accounts of one program share it.
 */
public final class Vault {

    private static final byte[] MAGIC = "OVLT".getBytes(StandardCharsets.US_ASCII);
    private static final byte VERSION = 1;
    static final int DEFAULT_ITERATIONS = 600_000;
    private static final int SALT_LEN = 16;
    private static final int NONCE_LEN = 12;
    private static final int HEADER_LEN = MAGIC.length + 1 + 4 + SALT_LEN + NONCE_LEN;
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final SecureRandom RANDOM = new SecureRandom();
    /** The key material of a vault without a master password (not a secret: such a vault only hides from a glance). */
    private static final String NO_PASSWORD = "orbit-vault-without-master-password";

    private final Path file;
    private final int iterations;
    private byte[] salt;
    private SecretKey key;
    private boolean passwordless;
    private final Map<String, Account> accounts;

    private Vault(Path file, int iterations, byte[] salt, SecretKey key, boolean passwordless, Map<String, Account> accounts) {
        this.file = file;
        this.iterations = iterations;
        this.salt = salt;
        this.key = key;
        this.passwordless = passwordless;
        this.accounts = accounts;
        accounts.values().forEach(Account::registerSecrets);
    }

    /**
     * Opens an existing vault that has no master password.
     *
     * @return the vault, or {@code null} when the file is missing, has a password or cannot be read
     */
    public static Vault openWithoutPassword(Path file) {
        if (!Files.exists(file)) {
            return null;
        }
        try {
            return open(file, NO_PASSWORD.toCharArray(), DEFAULT_ITERATIONS);
        } catch (VaultException e) {
            return null;
        }
    }

    /** Prepares a new vault without a master password (written on the first {@link #save()}). */
    public static Vault createWithoutPassword(Path file) throws VaultException {
        if (Files.exists(file)) {
            throw new VaultException("The vault already exists: " + file.getFileName());
        }
        return open(file, NO_PASSWORD.toCharArray(), DEFAULT_ITERATIONS);
    }

    /** Whether opening it needs a master password. */
    public synchronized boolean hasPassword() {
        return !passwordless;
    }

    /** Whether this is the vault's master password (always false for a vault without one). */
    public synchronized boolean isPassword(char[] password) throws VaultException {
        if (passwordless || password == null || password.length == 0) {
            return false;
        }
        SecretKey k = deriveKey(password, salt, iterations);
        return java.security.MessageDigest.isEqual(k.getEncoded(), key.getEncoded());
    }

    /**
     * Gives the vault a new master password, or none ({@code null} or empty), and saves it at once. On a failed save
     * the vault keeps its old password.
     */
    public synchronized void setPassword(char[] password) throws VaultException {
        boolean none = password == null || password.length == 0;
        byte[] newSalt = new byte[SALT_LEN];
        RANDOM.nextBytes(newSalt);
        SecretKey newKey = deriveKey(none ? NO_PASSWORD.toCharArray() : password, newSalt, iterations);
        byte[] oldSalt = salt;
        SecretKey oldKey = key;
        boolean oldNone = passwordless;
        salt = newSalt;
        key = newKey;
        passwordless = none;
        try {
            save();
        } catch (VaultException e) {
            salt = oldSalt;
            key = oldKey;
            passwordless = oldNone;
            throw e;
        }
    }

    /** Opens an existing vault, or prepares an empty one (written on the first {@link #save()}). */
    public static Vault open(Path file, char[] masterPassword) throws VaultException {
        return open(file, masterPassword, DEFAULT_ITERATIONS);
    }

    static Vault open(Path file, char[] masterPassword, int iterationsForNew) throws VaultException {
        if (masterPassword == null || masterPassword.length == 0) {
            throw new VaultException("The master password is empty");
        }
        if (!Files.exists(file)) {
            byte[] salt = new byte[SALT_LEN];
            RANDOM.nextBytes(salt);
            return new Vault(file, iterationsForNew, salt, deriveKey(masterPassword, salt, iterationsForNew),
                    isNoPassword(masterPassword), new TreeMap<>());
        }
        byte[] data;
        try {
            data = Files.readAllBytes(file);
        } catch (IOException e) {
            throw new VaultException("The vault cannot be read: " + e.getMessage(), e);
        }
        if (data.length < HEADER_LEN + 16 || !Arrays.equals(Arrays.copyOf(data, MAGIC.length), MAGIC)) {
            throw new VaultException("This is not the bot's vault: " + file.getFileName());
        }
        ByteBuffer header = ByteBuffer.wrap(data, MAGIC.length, HEADER_LEN - MAGIC.length);
        byte version = header.get();
        if (version != VERSION) {
            throw new VaultException("The vault is from another bot version (format " + version + ")");
        }
        int iterations = header.getInt();
        if (iterations < 10_000 || iterations > 10_000_000) {
            throw new VaultException("The vault is damaged");
        }
        byte[] salt = new byte[SALT_LEN];
        byte[] nonce = new byte[NONCE_LEN];
        header.get(salt).get(nonce);
        SecretKey key = deriveKey(masterPassword, salt, iterations);
        byte[] plain;
        try {
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, nonce));
            c.updateAAD(data, 0, HEADER_LEN);
            plain = c.doFinal(data, HEADER_LEN, data.length - HEADER_LEN);
        } catch (AEADBadTagException e) {
            throw new VaultException("Wrong master password or the file is damaged", e);
        } catch (GeneralSecurityException e) {
            throw new VaultException("Vault decryption error: " + e.getMessage(), e);
        }
        try {
            Map<String, Account> accounts = JSON.readValue(plain, new TypeReference<TreeMap<String, Account>>() { });
            return new Vault(file, iterations, salt, key, isNoPassword(masterPassword), accounts);
        } catch (IOException e) {
            throw new VaultException("The vault is damaged", e);
        } finally {
            Arrays.fill(plain, (byte) 0);
        }
    }

    public Path file() {
        return file;
    }

    /** Account names in alphabetical order. */
    public synchronized Map<String, Account> accounts() {
        return Collections.unmodifiableMap(new TreeMap<>(accounts)); // a copy: logins save while the window reads
    }

    public synchronized Account get(String name) {
        return accounts.get(name);
    }

    /** Adds or replaces an account; call {@link #save()} to persist. */
    public synchronized void put(String name, Account account) {
        if (name == null || !name.matches("[\\p{L}\\p{N}_.-]{1,64}")) {
            throw new IllegalArgumentException("Account name: letters, digits, «_», «.», «-», up to 64 characters.");
        }
        account.registerSecrets();
        accounts.put(name, account);
    }

    public synchronized boolean remove(String name) {
        return accounts.remove(name) != null;
    }

    /** Encrypts and writes the vault atomically; the file is readable only by the owner where supported. */
    public synchronized void save() throws VaultException {
        byte[] nonce = new byte[NONCE_LEN];
        RANDOM.nextBytes(nonce);
        ByteBuffer header = ByteBuffer.allocate(HEADER_LEN).put(MAGIC).put(VERSION).putInt(iterations).put(salt).put(nonce);
        byte[] plain = null;
        try {
            plain = JSON.writeValueAsBytes(accounts);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, nonce));
            c.updateAAD(header.array());
            byte[] cipher = c.doFinal(plain);
            byte[] out = ByteBuffer.allocate(HEADER_LEN + cipher.length).put(header.array()).put(cipher).array();

            Path dir = file.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            Path tmp = Files.createTempFile(dir, ".vault", ".tmp");
            try {
                restrictToOwner(tmp);
                Files.write(tmp, out);
                try {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException | GeneralSecurityException e) {
            throw new VaultException("The vault is not saved: " + e.getMessage(), e);
        } finally {
            if (plain != null) {
                Arrays.fill(plain, (byte) 0);
            }
        }
    }

    private static boolean isNoPassword(char[] password) {
        return Arrays.equals(password, NO_PASSWORD.toCharArray());
    }

    private static void restrictToOwner(Path p) {
        try {
            Files.setPosixFilePermissions(p, PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Windows: the file stays under the user's profile ACLs
        }
    }

    private static SecretKey deriveKey(char[] password, byte[] salt, int iterations) throws VaultException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
        try {
            byte[] raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            SecretKey key = new SecretKeySpec(raw, "AES");
            Arrays.fill(raw, (byte) 0);
            return key;
        } catch (GeneralSecurityException e) {
            throw new VaultException("No vault key: " + e.getMessage(), e);
        } finally {
            spec.clearPassword();
        }
    }
}
