package orbit.app.update;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * What this build is, written into the jar when it is built ({@code orbit/app/update.properties}, docs/UPDATE.md): the
 * release number (0 = a build made by hand, not a published release), the commit, where updates are published and the
 * public key their manifests are signed with. Without an address and a key the build never updates itself.
 *
 * @param release the published release's sequence number (it decides what is newer; never shown), 0 = none
 * @param version the version people see, «major.minor.patch» (docs/UPDATE.md «Version numbers»), empty = none
 * @param commit  the source commit, may be empty
 * @param url     the folder with {@code manifest.json}, {@code manifest.sig} and the zips, ending with {@code /}; empty = none
 * @param key     the Ed25519 public key (X.509, base64) the manifest is checked with; empty = none
 * @param committed the time of the commit it was built from (seconds since 1970; 0 = not known): a build made by hand
 *                takes a published release made from a later commit
 */
public record BuildInfo(int release, String version, String commit, String url, String key, long committed) {

    static final String RESOURCE = "/orbit/app/update.properties";

    private static volatile BuildInfo current;

    /** This build's own data, read once. */
    public static BuildInfo current() {
        BuildInfo b = current;
        if (b == null) {
            b = read();
            current = b;
        }
        return b;
    }

    /** Updates are possible: an address and a key were given when the build was made. */
    public boolean enabled() {
        return !url.isBlank() && !key.isBlank();
    }

    /** What people see: «1.2.0»; a build of the first numbering shows its sequence number; none = empty. */
    public String shown() {
        return !version.isBlank() ? version : release > 0 ? String.valueOf(release) : "";
    }

    static BuildInfo of(Properties p) {
        int release;
        try {
            release = Integer.parseInt(p.getProperty("release", "0").strip());
        } catch (NumberFormatException e) {
            release = 0;
        }
        String url = p.getProperty("url", "").strip();
        if (!url.isEmpty() && !url.endsWith("/")) {
            url += "/";
        }
        long committed;
        try {
            committed = Long.parseLong(p.getProperty("committed", "0").strip());
        } catch (NumberFormatException e) {
            committed = 0;
        }
        return new BuildInfo(release, p.getProperty("version", "").strip(), p.getProperty("commit", "").strip(), url,
                p.getProperty("key", "").strip(), committed);
    }

    private static BuildInfo read() {
        Properties p = new Properties();
        try (InputStream in = BuildInfo.class.getResourceAsStream(RESOURCE)) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            // no data: no updates
        }
        return of(p);
    }
}
