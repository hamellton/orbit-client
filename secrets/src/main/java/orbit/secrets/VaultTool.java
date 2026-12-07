package orbit.secrets;

import java.io.Console;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Command-line management of the account vault. Secrets are typed into the console or read
 * from a file, never passed as arguments (they would end up in shell history).
 *
 * <pre>
 *   vault list
 *   vault add &lt;name&gt; [--server int1] [--proxy socks5://host:port]
 *   vault import &lt;name&gt; &lt;creds.txt&gt; [--server int1]     # username on line 1, password on line 2, optional dosid on line 3
 *   vault set-dosid &lt;name&gt;
 *   vault set-server &lt;name&gt; &lt;server&gt;   # the default server, e.g. ru5 (others: orbit bot --account name@ru5)
 *   vault set-dosid &lt;name&gt; --server ru5   # the website session of one server of the login
 *   vault set-proxy &lt;name&gt;          # typed hidden: socks5://user:pass@host:port, host:port:user:pass…; Enter = none
 *   vault remove &lt;name&gt;
 *   vault password [--none]           # a new master password (typed twice), or --none: the vault opens without one
 *   options: --vault local/vault.bin
 * </pre>
 */
public final class VaultTool {

    public static final Path DEFAULT_FILE = Path.of("local", "vault.bin");

    private VaultTool() {
    }

    public static void main(String[] args) {
        try {
            System.exit(run(args));
        } catch (VaultException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    static int run(String[] args) throws VaultException {
        Path file = DEFAULT_FILE;
        String server = "int1";
        boolean serverGiven = false;
        String proxy = null;
        boolean noPassword = false;
        List<String> positional = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--vault" -> file = Path.of(args[++i]);
                case "--server" -> {
                    server = args[++i];
                    serverGiven = true;
                }
                case "--proxy" -> proxy = checkedProxy(args[++i]);
                case "--none" -> noPassword = true;
                default -> positional.add(args[i]);
            }
        }
        if (positional.isEmpty()) {
            System.err.println("Commands: list, add <name>, import <name> <file>, set-dosid <name>, set-server <name> <server>, set-proxy <name>, remove <name>, password [--none]");
            return 2;
        }
        String command = positional.get(0);
        boolean creating = !Files.exists(file);
        if (creating && !command.equals("add") && !command.equals("import")) {
            System.out.println("Vault " + file + " is not created yet. Add an account: vault add <name>");
            return 1;
        }
        Vault vault = MasterPassword.open(file);

        switch (command) {
            case "list" -> {
                if (vault.accounts().isEmpty()) {
                    System.out.println("No accounts.");
                }
                for (Map.Entry<String, Account> e : vault.accounts().entrySet()) {
                    System.out.println(e.getKey() + ": " + e.getValue());
                }
                return 0;
            }
            case "add" -> {
                String name = arg(positional, 1);
                Console c = console();
                String username = c.readLine("Login: ").strip();
                String password = new String(c.readPassword("Password (Enter — dosid only): "));
                String dosid = new String(c.readPassword("dosid (Enter — skip): ")).strip();
                vault.put(name, new Account(username, password.isEmpty() ? null : password, server,
                        dosid.isEmpty() ? null : dosid, proxy));
            }
            case "import" -> {
                String name = arg(positional, 1);
                Path creds = Path.of(arg(positional, 2));
                List<String> lines;
                try {
                    lines = Files.readAllLines(creds);
                } catch (IOException e) {
                    throw new VaultException("Could not read " + creds + ": " + e.getMessage(), e);
                }
                if (lines.size() < 2 || lines.get(0).isBlank() || lines.get(1).isBlank()) {
                    throw new VaultException("" + creds + " needs a login (line 1) and a password (line 2).");
                }
                String dosid = lines.size() > 2 ? dosidOf(lines.get(2)) : null;
                vault.put(name, new Account(lines.get(0).strip(), lines.get(1).strip(), server, dosid, proxy));
                System.out.println("Imported" + (dosid != null ? " (with dosid)" : "") + ". The file " + creds
                        + " can now be deleted.");
            }
            case "set-dosid" -> {
                String name = arg(positional, 1);
                Account a = existing(vault, name);
                String dosid = new String(console().readPassword("dosid: ")).strip();
                // with --server: the session of that server of the login (each server has its own)
                vault.put(name, serverGiven ? a.withDosidFor(server, dosid.isEmpty() ? null : dosid)
                        : a.withDosid(dosid.isEmpty() ? null : dosid));
            }
            case "set-server" -> {
                String name = arg(positional, 1);
                String to = arg(positional, 2).strip().toLowerCase(java.util.Locale.ROOT);
                if (!to.matches("[a-z]+\\d+")) {
                    throw new VaultException("Server code like int1, ru5: " + to);
                }
                vault.put(name, existing(vault, name).withServer(to));
                System.out.println("Account «" + name + "»: default server " + to
                        + " (saved sessions of other servers stay; another server — --account " + name + "@ru5).");
            }
            case "set-proxy" -> {
                String name = arg(positional, 1);
                Account a = existing(vault, name);
                System.out.println("Formats: socks5://login:password@address:port, http://…, address:port:login:password, address:port.");
                System.out.println("Without socks5:// or http:// the type is found at the first connection.");
                String text = checkedProxy(new String(console().readPassword("Proxy (Enter — no proxy): ")));
                Account updated = a.withProxy(text);
                vault.put(name, updated);
                System.out.println("Account «" + name + "»: " + updated.proxySpec().describe()
                        + ". Checked when the bot starts (or orbit proxy-check --account " + name + ").");
            }
            case "password" -> {
                char[] next = new char[0];
                if (!noPassword) {
                    Console c = console();
                    next = c.readPassword("New master password (Enter — none): ");
                    char[] again = next.length == 0 ? next : c.readPassword("Repeat the new master password: ");
                    boolean same = java.util.Arrays.equals(next, again);
                    if (again != next) {
                        java.util.Arrays.fill(again, '\0');
                    }
                    if (!same) {
                        java.util.Arrays.fill(next, '\0');
                        throw new VaultException("The passwords do not match.");
                    }
                }
                try {
                    vault.setPassword(next);
                } finally {
                    java.util.Arrays.fill(next, '\0');
                }
                System.out.println(vault.hasPassword() ? "The vault has a new master password."
                        : "The vault has no master password now: it opens without asking.");
                return 0;
            }
            case "remove" -> {
                String name = arg(positional, 1);
                if (!vault.remove(name)) {
                    throw new VaultException("Account «" + name + "» not found.");
                }
            }
            default -> {
                System.err.println("Unknown command: " + command);
                return 2;
            }
        }
        vault.save();
        System.out.println("Saved to " + vault.file());
        return 0;
    }

    /** The proxy text if it parses ({@code null} = none), else a message for the user. */
    static String checkedProxy(String text) throws VaultException {
        try {
            return ProxySpec.parse(text).direct() ? null : text.strip();
        } catch (IllegalArgumentException e) {
            throw new VaultException("The proxy does not fit: " + e.getMessage() + ".");
        }
    }

    private static Account existing(Vault vault, String name) throws VaultException {
        Account a = vault.get(name);
        if (a == null) {
            throw new VaultException("Account «" + name + "» not found.");
        }
        return a;
    }

    private static String arg(List<String> positional, int i) throws VaultException {
        if (positional.size() <= i) {
            throw new VaultException("Missing a parameter of command " + positional.get(0) + ".");
        }
        return positional.get(i);
    }

    private static Console console() throws VaultException {
        Console c = System.console();
        if (c == null) {
            throw new VaultException("Input needs a console: run it from a terminal.");
        }
        return c;
    }

    /** Line 3 of a credentials file: {@code dosid}, {@code dosid: X}, {@code dosid=X}; {@code null} if empty. */
    static String dosidOf(String line) {
        String v = line.strip();
        int cut = Math.max(v.lastIndexOf(' '), Math.max(v.lastIndexOf(':'), v.lastIndexOf('=')));
        v = v.substring(cut + 1).strip();
        return v.isEmpty() || v.equalsIgnoreCase("dosid") ? null : v;
    }

}
