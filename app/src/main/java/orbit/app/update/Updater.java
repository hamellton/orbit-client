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
 *       out the usual way (as by their stop files) — an account in a gate, LoW or an escort only once it is back on an
 *       ordinary map, never amid a run — and the program restarts with them once all are out.</li>
 * </ul>
 * Both only with the setting «Update the bot by itself» on ({@code local/update.properties}, on by default); off, the
 * program only tells what is available, and «Install now» in the settings does the same on demand.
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
    /** Per account: it is amid a run now (a gate, LoW, an escort) — a regular update waits for its end. */
    private static final java.util.Map<String, java.util.function.BooleanSupplier> IN_RUN = new ConcurrentHashMap<>();
    /** The setting's file; tests point it elsewhere ({@code orbit.update.file}). */
    static final Path SETTINGS = Path.of(System.getProperty("orbit.update.file", "local/update.properties"));
    private static volatile Boolean auto;
    /** «Install now» was pressed: the next check installs what is published, as an automatic update would. */
    private static volatile boolean installNow;
    /** The newest release seen published, 0 = none seen. */
    private static volatile int available;
    /** The newest version seen published, as people see it, empty = none. */
    private static volatile String availableShown = "";
    private static final List<String> ORDER = new ArrayList<>();
    /** Accounts whose sessions ended after a patch was met. */
    private static final Set<String> PATCHED = ConcurrentHashMap.newKeySet();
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
        log.info("Updates: on (version {})", b.shown());
        Thread.ofPlatform().name("updater").daemon().start(u::loop);
    }

    /** The watch runs: an outdated protocol waits for the update instead of stopping the account. */
    public static boolean active() {
        return running != null;
    }

    public static void accountStarted(String account) {
        accountStarted(account, () -> false);
    }

    /** @param inRun says whether the account is amid a run (a gate, LoW, an escort) now */
    public static void accountStarted(String account, java.util.function.BooleanSupplier inRun) {
        IN_RUN.put(account, inRun);
        if (ACTIVE.add(account)) {
            synchronized (ORDER) {
                ORDER.remove(account);
                ORDER.add(account);
            }
        }
    }

    public static void accountEnded(String account) {
        if (required != null) {
            PATCHED.add(account); // stopped by the patch (the setting off): started again after «Install now»
        }
        IN_RUN.remove(account);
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

    /**
     * The published release is newer than this build: a published build by its sequence number; a build made by hand
     * (release 0) by its commit's time — a release made from a later commit (2026-12-10: a build made by hand never took a
     * release by itself, so a machine updated once by hand stopped following the releases); «Install now» always.
     */
    static boolean newer(Manifest m, BuildInfo build, boolean installNow) {
        if (build.release() > 0) {
            return m.release() > build.release();
        }
        return installNow || build.committed() > 0 && m.committed() > build.committed();
    }

    /** The setting «Update the bot by itself»: on unless turned off. */
    public static boolean auto() {
        Boolean a = auto;
        if (a == null) {
            java.util.Properties p = new java.util.Properties();
            try (var in = Files.newInputStream(SETTINGS)) {
                p.load(in);
            } catch (IOException e) {
                // no file: the default
            }
            a = !"false".equalsIgnoreCase(p.getProperty("auto", "true").strip());
            auto = a;
        }
        return a;
    }

    public static void setAuto(boolean on) {
        auto = on;
        java.util.Properties p = new java.util.Properties();
        p.setProperty("auto", String.valueOf(on));
        try {
            if (SETTINGS.getParent() != null) {
                Files.createDirectories(SETTINGS.getParent());
            }
            try (var out = Files.newOutputStream(SETTINGS)) {
                p.store(out, "The bot updates itself (docs/UPDATE.md)");
            }
        } catch (IOException e) {
            log.warn("Updates: setting not saved: {}", e.getMessage());
        }
        log.info("Updates: update the bot by itself — {}", on ? "on" : "off");
    }

    /**
     * What the settings window shows.
     *
     * @param release   this build's release, 0 = made by hand
     * @param available the newest release seen published, 0 = none seen yet
     * @param patch     the game was updated and this build cannot play it
     * @param enabled   this build can update itself at all (an address and a key, an installed build)
     */
    public record Status(int release, int available, boolean patch, boolean enabled, String shown, String availableShown) {
        /** A newer program than this one is published (or needed after a patch and published). */
        public boolean newer() {
            return available > release || patch && available > 0;
        }
    }

    public static Status status() {
        BuildInfo b = BuildInfo.current();
        return new Status(b.release(), available, required != null, running != null, b.shown(), availableShown);
    }

    private static void seen(Manifest m) {
        if (m.release() >= available) {
            available = m.release();
            availableShown = m.shown();
        }
    }

    /** «Install now»: install the published release at the next check, even with the setting off. */
    public static void installNow() {
        installNow = true;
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
        java.util.Set<String> asked = new java.util.HashSet<>();
        while (true) {
            try {
                Thread.sleep(5_000);
            } catch (InterruptedException e) {
                return;
            }
            now = System.currentTimeMillis();
            try {
                String need = required;
                boolean go = auto() || installNow;
                if (need != null && now >= nextRequired) {
                    nextRequired = now + REQUIRED_EVERY.toMillis();
                    Manifest m = fetch();
                    if (m != null && need.equalsIgnoreCase(m.protocolHash())) {
                        seen(m);
                        if (go) {
                            stage(m);
                        }
                    } else if (now >= nextNotice) {
                        nextNotice = now + RELEASE_EVERY.toMillis();
                        log.info("Bot update: the game was updated, the new bot version is not published yet — checking every {} min",
                                REQUIRED_EVERY.toMinutes());
                    }
                }
                if (need == null && restartWith == null && (now >= nextRelease || installNow)) {
                    nextRelease = now + RELEASE_EVERY.toMillis();
                    Manifest m = fetch();
                    if (m != null) {
                        seen(m);
                        boolean newer = newer(m, build, installNow);
                        if (newer && go && !installNow && failedLately(appDir.resolve("update").resolve(ATTEMPT),
                                m.release(), build.release(), now)) {
                            if (failedTold != m.release()) {
                                failedTold = m.release();
                                log.warn("Bot update: installing version {} did not go through last time (its files are held —"
                                        + " is another program from this folder running?) — trying again in {} min", m.shown(),
                                        ATTEMPT_BACKOFF.toMinutes());
                            }
                            newer = false;
                        }
                        if (newer && go) {
                            stage(m);
                            restartWith = new ArrayList<>(activeInOrder());
                            asked.clear();
                            if (!restartWith.isEmpty()) {
                                log.info("Bot update: version {} — logging the accounts out to install it: {}", m.shown(),
                                        String.join(", ", restartWith));
                            }
                        } else if (installNow && !newer) {
                            installNow = false;
                            log.info("Bot update: this is the newest version ({})", build.shown());
                        }
                    }
                }
                if (staged != null && need == null && restartWith != null) {
                    // a regular update: each account out once it is not amid a run; one that started since is out too
                    for (String a : activeInOrder()) {
                        if (!restartWith.contains(a)) {
                            restartWith.add(a);
                        }
                        if (!asked.contains(a) && !inRun(a)) {
                            asked.add(a);
                            Files.createDirectories(Path.of("local"));
                            Files.writeString(Path.of("local", "stop-" + a), "update");
                        }
                    }
                }
                if (staged != null) {
                    if (need != null ? IN_GAME.isEmpty() : restartWith != null && ACTIVE.isEmpty()) {
                        apply(need != null ? withPatched(activeInOrder()) : restartWith);
                    }
                }
            } catch (Manifest.BadSignature e) {
                log.warn("Bot update: {} — ignored", e.getMessage());
            } catch (IOException | GeneralSecurityException | RuntimeException e) {
                log.warn("Bot update: check failed: {}", e.getMessage());
            }
        }
    }

    private static List<String> withPatched(List<String> active) {
        List<String> out = new ArrayList<>(active);
        synchronized (ORDER) {
            for (String a : ORDER) {
                if (PATCHED.contains(a) && !out.contains(a)) {
                    out.add(a);
                }
            }
        }
        return out;
    }

    private static boolean inRun(String account) {
        java.util.function.BooleanSupplier f = IN_RUN.get(account);
        try {
            return f != null && f.getAsBoolean();
        } catch (RuntimeException e) {
            return false;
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
        log.info("Bot update: version {} downloaded", m.shown());
    }

    /**
     * The last install tried ({@code update/attempt.properties}: release, when): a program that is still older than it after
     * the restart had its install fail — on Windows a second program from the same folder holds the files (live 2026-12-09:
     * an idle manager beside the running one downloaded, «installed» and restarted every minute, 9 times in 10 minutes,
     * «update failed: the program's files could not be moved»). That release is left alone for {@link #ATTEMPT_BACKOFF}.
     */
    static final String ATTEMPT = "attempt.properties";
    static final java.time.Duration ATTEMPT_BACKOFF = java.time.Duration.ofMinutes(30);
    private long failedTold;

    /** The install of {@code release} was tried within {@link #ATTEMPT_BACKOFF} and this build is still older. */
    static boolean failedLately(Path file, long release, long buildRelease, long nowMs) {
        if (buildRelease >= release) {
            return false;
        }
        java.util.Properties p = new java.util.Properties();
        try (var in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException e) {
            return false;
        }
        try {
            long tried = Long.parseLong(p.getProperty("release", "0").strip());
            long at = Long.parseLong(p.getProperty("at", "0").strip());
            return tried == release && nowMs - at >= 0 && nowMs - at < ATTEMPT_BACKOFF.toMillis();
        } catch (NumberFormatException e) {
            return false;
        }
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
        // which version was tried and when: a program still older after its restart knows the install did not go through
        Files.writeString(appDir.resolve("update").resolve(ATTEMPT), "release=" + staged.release() + "\nat="
                + System.currentTimeMillis() + "\n", StandardCharsets.UTF_8);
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
        log.info("Bot update: installing version {} and starting again with {}", staged.shown(),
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
