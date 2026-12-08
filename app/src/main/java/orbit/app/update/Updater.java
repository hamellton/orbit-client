package orbit.app.update;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The bot updates itself (docs/UPDATE.md), the way a self-updating program does: it reads the published release's
 * manifest, trusts it only with the right signature, downloads the archive, checks its SHA-256, unpacks it beside the
 * program and restarts through a small script that swaps the program's {@code lib}/{@code bin} and starts it again with
 * the same accounts.
 * <ul>
 *   <li>After a game patch (required): the accounts wait offline («Waiting for the bot update»); the manifest is read
 *       every 2 minutes until a release speaking the server's new protocol is published; it is installed once no
 *       account is in the game.</li>
 *   <li>A newer release (only for a build that is a release itself, every 30 minutes): the accounts that run are logged
 *       out the usual way (as by their stop files), and the program restarts with them once all are out.</li>
 * </ul>
 * One small request every few minutes, nothing per frame.
 */
public final class Updater {

    private static final Logger log = LoggerFactory.getLogger("orbit.app.update");

    static final Duration REQUIRED_EVERY = Duration.ofMinutes(2);
    static final Duration RELEASE_EVERY = Duration.ofMinutes(30);
    static final Duration FIRST_CHECK = Duration.ofMinutes(1);
    /** How long an account waits offline for the update before it tries the game again. */
    public static final Duration WAIT_FOR_UPDATE = Duration.ofMinutes(10);
    /** What an account says while it waits. */
    public static final String WAITING = "Waiting for the bot update";

    /** Accounts whose sessions run (their session loop), in start order. */
    private static final Set<String> ACTIVE = ConcurrentHashMap.newKeySet();
    /** Accounts connected to the game now. */
    private static final Set<String> IN_GAME = ConcurrentHashMap.newKeySet();
    private static final List<String> ORDER = new ArrayList<>();
    /** The protocol hash the game server asks for since a patch; {@code null} = none. */
    private static volatile String required;
    private static volatile Updater running;

    private final BuildInfo build;
    private final Path appDir;
    private final List<String> args;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    private Manifest staged;
    private Path stagedDir;
    /** A newer release: the accounts logged out for it, started again after it. */
    private List<String> restartWith;
    private long nextNotice;

    private Updater(BuildInfo build, Path appDir, List<String> args) {
        this.build = build;
        this.appDir = appDir;
        this.args = List.copyOf(args);
    }

    /** Starts the update watch once, when this build can update itself. */
    public static synchronized void start(List<String> args) {
        if (running != null) {
            return;
        }
        BuildInfo b = BuildInfo.current();
        if (!b.enabled()) {
            log.info("Updates: off — this build has no update address");
            return;
        }
        Path app = installedAppDir();
        if (app == null) {
            log.info("Updates: off — not run from an installed build");
            return;
        }
        Updater u = new Updater(b, app, args);
        running = u;
        log.info("Updates: on (release {})", b.release());
        Thread.ofPlatform().name("updater").daemon().start(u::loop);
    }

    /** The watch runs: an outdated protocol waits for the update instead of stopping the account. */
    public static boolean active() {
        return running != null;
    }

    public static void accountStarted(String account) {
        if (ACTIVE.add(account)) {
            synchronized (ORDER) {
                ORDER.remove(account);
                ORDER.add(account);
            }
        }
    }

    public static void accountEnded(String account) {
        ACTIVE.remove(account);
        IN_GAME.remove(account);
    }

    public static void inGame(String account, boolean connected) {
        if (connected) {
            IN_GAME.add(account);
        } else {
            IN_GAME.remove(account);
        }
    }

    /** The game server refused this build's protocol: look for the release that speaks {@code serverHash}. */
    public static void protocolOutdated(String serverHash) {
        if (serverHash != null && !serverHash.isBlank()) {
            required = serverHash;
        }
    }

    private static List<String> activeInOrder() {
        synchronized (ORDER) {
            List<String> out = new ArrayList<>();
            for (String a : ORDER) {
                if (ACTIVE.contains(a)) {
                    out.add(a);
                }
            }
            return out;
        }
    }

    private void loop() {
        long now = System.currentTimeMillis();
        long nextRelease = now + FIRST_CHECK.toMillis();
        long nextRequired = 0;
        while (true) {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                return;
            }
            now = System.currentTimeMillis();
            try {
                String need = required;
                if (need != null && now >= nextRequired) {
                    nextRequired = now + REQUIRED_EVERY.toMillis();
                    Manifest m = fetch();
                    if (m != null && need.equalsIgnoreCase(m.protocolHash())) {
                        stage(m);
                    } else if (now >= nextNotice) {
                        nextNotice = now + RELEASE_EVERY.toMillis();
                        log.info("Bot update: the game was updated, the new bot version is not published yet — checking every {} min",
                                REQUIRED_EVERY.toMinutes());
                    }
                }
                if (need == null && build.release() > 0 && restartWith == null && now >= nextRelease) {
                    nextRelease = now + RELEASE_EVERY.toMillis();
                    Manifest m = fetch();
                    if (m != null && m.release() > build.release()) {
                        stage(m);
                        restartWith = activeInOrder();
                        if (!restartWith.isEmpty()) {
                            log.info("Bot update: release {} — logging the accounts out to install it: {}", m.release(),
                                    String.join(", ", restartWith));
                            for (String a : restartWith) {
                                Files.createDirectories(Path.of("local"));
                                Files.writeString(Path.of("local", "stop-" + a), "update");
                            }
                        }
                    }
                }
                if (staged != null) {
                    if (need != null ? IN_GAME.isEmpty() : restartWith != null && ACTIVE.isEmpty()) {
                        apply(need != null ? activeInOrder() : restartWith);
                    }
                }
            } catch (Manifest.BadSignature e) {
                log.warn("Bot update: {} — ignored", e.getMessage());
            } catch (IOException | GeneralSecurityException | RuntimeException e) {
                log.warn("Bot update: check failed: {}", e.getMessage());
            }
        }
    }

    private Manifest fetch() throws IOException, GeneralSecurityException {
        byte[] json = get("manifest.json");
        byte[] sig = get("manifest.sig");
        return Manifest.verified(json, sig, build.key());
    }

    private byte[] get(String name) throws IOException {
        HttpRequest r = HttpRequest.newBuilder(URI.create(build.url() + name)).timeout(Duration.ofSeconds(30)).GET().build();
        try {
            HttpResponse<byte[]> res = http.send(r, HttpResponse.BodyHandlers.ofByteArray());
            if (res.statusCode() != 200) {
                throw new IOException(name + ": HTTP " + res.statusCode());
            }
            return res.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted");
        }
    }

    /** Downloads, checks and unpacks the release beside the program once. */
    private void stage(Manifest m) throws IOException, GeneralSecurityException {
        if (staged != null && staged.release() == m.release()) {
            return;
        }
        Path dir = appDir.resolve("update");
        Files.createDirectories(dir);
        Path zip = dir.resolve(m.zip());
        HttpRequest r = HttpRequest.newBuilder(URI.create(build.url() + m.zip())).timeout(Duration.ofMinutes(10)).GET().build();
        try {
            HttpResponse<Path> res = http.send(r, HttpResponse.BodyHandlers.ofFile(zip));
            if (res.statusCode() != 200) {
                throw new IOException(m.zip() + ": HTTP " + res.statusCode());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted");
        }
        if (Files.size(zip) != m.size() || !m.sha256().equalsIgnoreCase(sha256(zip))) {
            Files.deleteIfExists(zip);
            throw new IOException("the downloaded archive does not match the signed manifest");
        }
        Path out = dir.resolve("release-" + m.release());
        deleteTree(out);
        unzip(zip, out);
        Path root = programRoot(out);
        if (root == null) {
            throw new IOException("the archive has no program (lib and bin)");
        }
        Files.deleteIfExists(zip);
        staged = m;
        stagedDir = root;
        log.info("Bot update: release {} downloaded", m.release());
    }

    /** Writes the install script, starts it and closes the program. */
    private void apply(List<String> accounts) throws IOException {
        boolean windows = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        List<String> next = Restart.arguments(args, accounts);
        String work = Path.of("").toAbsolutePath().toString();
        long pid = ProcessHandle.current().pid();
        Path script = appDir.resolve("update").resolve(windows ? "install-update.bat" : "install-update.sh");
        String text = windows
                ? Restart.windows(pid, work, appDir.toString(), stagedDir.toString(), stamp, accounts, next)
                : Restart.unix(pid, work, appDir.toString(), stagedDir.toString(), stamp, accounts, next);
        Files.writeString(script, text, StandardCharsets.UTF_8);
        Path out = appDir.resolve("update").resolve("install-update.log");
        ProcessBuilder pb;
        if (windows) {
            pb = new ProcessBuilder("powershell", "-NoProfile", "-WindowStyle", "Hidden", "-Command",
                    "Start-Process -FilePath '" + script.toString().replace("'", "''") + "' -WindowStyle Minimized");
        } else if (Files.isExecutable(Path.of("/usr/bin/setsid")) || Files.isExecutable(Path.of("/bin/setsid"))) {
            pb = new ProcessBuilder("setsid", "sh", script.toString());
        } else {
            pb = new ProcessBuilder("nohup", "sh", script.toString());
        }
        pb.redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.appendTo(out.toFile()));
        log.info("Bot update: installing release {} and starting again with {}", staged.release(),
                accounts.isEmpty() ? "no accounts" : String.join(", ", accounts));
        pb.start();
        cleanOld();
        System.exit(0);
    }

    /** Keeps the three newest put-aside programs. */
    private void cleanOld() {
        try (var s = Files.list(appDir)) {
            List<Path> prev = s.filter(p -> p.getFileName().toString().matches("(lib|bin)\\.prev-\\d{8}-\\d{6}"))
                    .sorted().toList();
            int keep = 6; // lib and bin of three
            for (int i = 0; i < prev.size() - keep; i++) {
                deleteTree(prev.get(i));
            }
        } catch (IOException e) {
            // old copies stay
        }
    }

    /** The folder above {@code lib} of the running jar; {@code null} when not run from an installed build. */
    static Path installedAppDir() {
        try {
            Path jar = Path.of(Updater.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path lib = jar.getParent();
            if (lib == null || !lib.getFileName().toString().equals("lib") || !Files.isRegularFile(jar)) {
                return null;
            }
            Path app = lib.getParent();
            return app != null && Files.isDirectory(app.resolve("bin")) ? app.toAbsolutePath() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** The folder holding {@code lib} and {@code bin}: the unpacked folder itself or one level down. */
    static Path programRoot(Path unpacked) throws IOException {
        if (Files.isDirectory(unpacked.resolve("lib")) && Files.isDirectory(unpacked.resolve("bin"))) {
            return unpacked;
        }
        try (var s = Files.list(unpacked)) {
            for (Path p : s.toList()) {
                if (Files.isDirectory(p.resolve("lib")) && Files.isDirectory(p.resolve("bin"))) {
                    return p;
                }
            }
        }
        return null;
    }

    static void unzip(Path zip, Path out) throws IOException {
        Files.createDirectories(out);
        Path base = out.toAbsolutePath().normalize();
        try (InputStream in = Files.newInputStream(zip); ZipInputStream z = new ZipInputStream(in)) {
            for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
                Path p = base.resolve(e.getName()).normalize();
                if (!p.startsWith(base)) {
                    throw new IOException("bad entry in the archive: " + e.getName());
                }
                if (e.isDirectory()) {
                    Files.createDirectories(p);
                } else {
                    Files.createDirectories(p.getParent());
                    Files.copy(z, p, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    static String sha256(Path file) throws IOException, GeneralSecurityException {
        MessageDigest d = MessageDigest.getInstance("SHA-256");
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[65536];
            for (int n; (n = in.read(buf)) > 0; ) {
                d.update(buf, 0, n);
            }
        }
        return HexFormat.of().formatHex(d.digest());
    }

    private static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) {
            return;
        }
        try (var s = Files.walk(p)) {
            for (Path x : s.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(x);
            }
        }
    }
}
