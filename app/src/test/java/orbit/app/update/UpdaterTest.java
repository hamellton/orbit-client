package orbit.app.update;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class UpdaterTest {

    private static final String JSON = """
            {"release":7,"version":"1.2.0","commit":"abc123","protocolHash":"0d0ffeaada6f418a48a1e5553fced0c1","zip":"orbit-7.zip",
             "sha256":"%s","size":1234}""".formatted("a".repeat(64));

    private static KeyPair keys() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    private static byte[] sign(KeyPair k, byte[] data) throws Exception {
        Signature s = Signature.getInstance("Ed25519");
        s.initSign(k.getPrivate());
        s.update(data);
        return s.sign();
    }

    private static String pub(KeyPair k) {
        return Base64.getEncoder().encodeToString(k.getPublic().getEncoded());
    }

    @Test
    void signedManifestIsRead() throws Exception {
        KeyPair k = keys();
        byte[] json = JSON.getBytes(StandardCharsets.UTF_8);
        Manifest m = Manifest.verified(json, sign(k, json), pub(k));
        assertEquals(7, m.release());
        assertEquals("1.2.0", m.shown(), "people see the version, the sequence number decides");
        assertEquals("orbit-7.zip", m.zip());
        assertEquals("0d0ffeaada6f418a48a1e5553fced0c1", m.protocolHash());
    }

    @Test
    void anotherKeyOrAChangedManifestIsRefused() throws Exception {
        KeyPair k = keys();
        KeyPair other = keys();
        byte[] json = JSON.getBytes(StandardCharsets.UTF_8);
        assertThrows(Manifest.BadSignature.class, () -> Manifest.verified(json, sign(other, json), pub(k)));
        byte[] changed = JSON.replace("orbit-7.zip", "evil-7.zip").getBytes(StandardCharsets.UTF_8);
        assertThrows(Manifest.BadSignature.class, () -> Manifest.verified(changed, sign(k, json), pub(k)));
    }

    @Test
    void aManifestPointingOutOfItsFolderIsRefused() throws Exception {
        KeyPair k = keys();
        byte[] json = JSON.replace("orbit-7.zip", "../orbit-7.zip").getBytes(StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> Manifest.verified(json, sign(k, json), pub(k)));
    }

    @Test
    void buildInfoWithoutAddressOrKeyDoesNotUpdate() {
        Properties p = new Properties();
        assertTrue(!BuildInfo.of(p).enabled());
        p.setProperty("url", "http://example.invalid/orbit");
        p.setProperty("key", "AAAA");
        p.setProperty("release", "5");
        BuildInfo b = BuildInfo.of(p);
        assertTrue(b.enabled());
        assertEquals("http://example.invalid/orbit/", b.url());
        assertEquals(5, b.release());
        assertEquals("5", b.shown(), "a build of the first numbering shows its number");
        p.setProperty("version", "1.0.0");
        assertEquals("1.0.0", BuildInfo.of(p).shown());
    }

    @Test
    void aBuildMadeByHandTakesAReleaseFromALaterCommit() {
        Manifest r = new Manifest(15, "1.1.10", "c", "h", "orbit-15.zip", "0".repeat(64), 1, 2_000);
        BuildInfo hand = new BuildInfo(0, "", "c0", "u/", "k", 1_000);
        assertTrue(Updater.newer(r, hand, false), "a release made later than the hand build");
        assertTrue(!Updater.newer(new Manifest(15, "1.1.10", "c", "h", "z.zip", "0".repeat(64), 1, 900), hand, false),
                "an older commit: the hand build keeps its newer code");
        assertTrue(!Updater.newer(new Manifest(15, "1.1.10", "c", "h", "z.zip", "0".repeat(64), 1, 0), hand, false),
                "a manifest of an older builder (no commit time): not taken by itself");
        assertTrue(Updater.newer(new Manifest(15, "1.1.10", "c", "h", "z.zip", "0".repeat(64), 1, 0), hand, true),
                "«Install now» always");
        assertTrue(!Updater.newer(r, new BuildInfo(0, "", "", "u/", "k", 0), false), "a hand build without a commit time");
        BuildInfo published = new BuildInfo(14, "1.1.9", "c1", "u/", "k", 3_000);
        assertTrue(Updater.newer(r, published, false), "a published build: by the sequence number");
        assertTrue(!Updater.newer(new Manifest(14, "1.1.9", "c", "h", "z.zip", "0".repeat(64), 1, 9_000), published, false));
    }

    @Test
    void managerStartsAgainWithTheAccountsThatRan() {
        assertEquals(List.of("manager", "--headless", "--account", "a", "--account", "c"),
                Restart.arguments(List.of("manager", "--account", "a", "--headless", "--account", "b"), List.of("a", "c")));
        assertEquals(List.of("manager", "--account", "x"), Restart.arguments(List.of(), List.of("x")));
        assertEquals(List.of("bot", "--account", "a", "--headless"),
                Restart.arguments(List.of("bot", "--account", "a", "--headless"), List.of("a")));
    }

    @Test
    void windowsScriptSwapsAndRestoresAndStartsAgain() {
        String s = Restart.windows(4242, "C:\\orbit", "C:\\orbit\\app", "C:\\orbit\\app\\update\\release-7\\orbit-0.1.0",
                "20261208-120000", List.of("pilot1"), List.of("manager", "--account", "pilot1"));
        assertTrue(s.contains("PID eq 4242"));
        assertTrue(s.contains("ren \"C:\\orbit\\app\\lib\" lib.prev-20261208-120000"));
        assertTrue(s.contains("move \"C:\\orbit\\app\\update\\release-7\\orbit-0.1.0\\bin\" \"C:\\orbit\\app\\bin\""));
        assertTrue(s.contains("del /q \"local\\stop-pilot1\""));
        assertTrue(s.contains("\"C:\\orbit\\app\\bin\\orbit.bat\" \"manager\" \"--account\" \"pilot1\""));
        assertTrue(s.contains("\r\n"));
        // started hidden: every step is written into the install log, the failure too
        String log = ">> \"C:\\orbit\\app\\update\\install-update.log\"";
        assertTrue(s.contains("update installed 20261208-120000 " + log), s);
        assertTrue(s.contains("update failed, the old program kept " + log), s);
        assertTrue(s.contains("program closed, installing " + log), s);
        assertTrue(s.contains("nothing changed " + log), "the first move failing is logged too");
        assertTrue(s.contains("lib.prev-20261208-120000 2" + log.substring(0, 0) + ">> "), "Windows' own error text into the log");
    }

    @Test
    void zipEntriesOutsideTheFolderAreRefused(@TempDir Path dir) throws IOException {
        Path zip = dir.resolve("bad.zip");
        try (OutputStream o = Files.newOutputStream(zip); ZipOutputStream z = new ZipOutputStream(o)) {
            z.putNextEntry(new ZipEntry("../outside.txt"));
            z.write(1);
            z.closeEntry();
        }
        assertThrows(IOException.class, () -> Updater.unzip(zip, dir.resolve("out")));
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void unixScriptInstallsTheReleaseAndStartsTheProgramAgain(@TempDir Path dir) throws Exception {
        Path app = dir.resolve("app");
        Files.createDirectories(app.resolve("lib"));
        Files.createDirectories(app.resolve("bin"));
        Files.writeString(app.resolve("lib").resolve("app.jar"), "old");
        // the new release in a zip, as published: orbit-0.1.0/{lib,bin}
        Path zip = dir.resolve("orbit-7.zip");
        try (OutputStream o = Files.newOutputStream(zip); ZipOutputStream z = new ZipOutputStream(o)) {
            z.putNextEntry(new ZipEntry("orbit-0.1.0/lib/app.jar"));
            z.write("new".getBytes(StandardCharsets.UTF_8));
            z.closeEntry();
            z.putNextEntry(new ZipEntry("orbit-0.1.0/bin/orbit"));
            z.write("#!/bin/sh\necho \"$@\" > started.txt\n".getBytes(StandardCharsets.UTF_8));
            z.closeEntry();
        }
        Path unpacked = app.resolve("update").resolve("release-7");
        Updater.unzip(zip, unpacked);
        Path root = Updater.programRoot(unpacked);
        Path work = dir.resolve("work");
        Files.createDirectories(work.resolve("local"));
        Files.writeString(work.resolve("local").resolve("stop-a"), "update");
        Process gone = new ProcessBuilder("true").start();
        gone.waitFor();
        String script = Restart.unix(gone.pid(), work.toString(), app.toString(), root.toString(), "20261208-120000",
                List.of("a"), List.of("manager", "--account", "a"));
        Path sh = dir.resolve("install.sh");
        Files.writeString(sh, script);
        Process p = new ProcessBuilder("sh", sh.toString()).redirectErrorStream(true).start();
        assertTrue(p.waitFor(30, TimeUnit.SECONDS));
        assertEquals("new", Files.readString(app.resolve("lib").resolve("app.jar")));
        assertEquals("old", Files.readString(app.resolve("lib.prev-20261208-120000").resolve("app.jar")));
        assertTrue(!Files.exists(work.resolve("local").resolve("stop-a")));
        Path started = work.resolve("started.txt");
        for (int i = 0; i < 50 && !Files.exists(started); i++) {
            Thread.sleep(100);
        }
        assertEquals("manager --account a", Files.readString(started).strip());
    }

    @org.junit.jupiter.api.Test
    void aReleaseWhoseInstallDidNotGoThroughIsLeftAloneForAWhile(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir)
            throws Exception {
        // live 2026-12-09: an idle manager beside the running one «installed» and restarted every minute, its files held
        java.nio.file.Path f = dir.resolve(Updater.ATTEMPT);
        long now = 1_000_000_000L;
        org.junit.jupiter.api.Assertions.assertFalse(Updater.failedLately(f, 9, 8, now), "nothing tried yet");
        java.nio.file.Files.writeString(f, "release=9\nat=" + (now - 60_000) + "\n");
        org.junit.jupiter.api.Assertions.assertTrue(Updater.failedLately(f, 9, 8, now), "tried a minute ago, still on 8");
        org.junit.jupiter.api.Assertions.assertFalse(Updater.failedLately(f, 9, 9, now), "on it now: it went through");
        org.junit.jupiter.api.Assertions.assertFalse(Updater.failedLately(f, 10, 8, now), "a newer release is tried");
        org.junit.jupiter.api.Assertions.assertFalse(Updater.failedLately(f, 9, 8, now + Updater.ATTEMPT_BACKOFF.toMillis()),
                "after the wait: again");
    }

    @Test
    void anAccountStoppedByHandIsNotStartedAgainByAnUpdate() {
        Updater.accountStarted("hand-a");
        Updater.accountStarted("hand-b");
        Updater.stoppedByHand("hand-a"); // still logging out: active, yet stopped by hand
        java.util.List<String> again = Updater.activeInOrder();
        org.junit.jupiter.api.Assertions.assertFalse(again.contains("hand-a"), "stopped by hand: not started again");
        org.junit.jupiter.api.Assertions.assertTrue(again.contains("hand-b"));
        Updater.accountStarted("hand-a"); // started by hand again: counts again
        org.junit.jupiter.api.Assertions.assertTrue(Updater.activeInOrder().contains("hand-a"));
        Updater.accountEnded("hand-a");
        Updater.accountEnded("hand-b");
    }
}
