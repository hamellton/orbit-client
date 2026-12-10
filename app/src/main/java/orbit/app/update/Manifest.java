package orbit.app.update;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * The published release ({@code manifest.json}), trusted only when {@code manifest.sig} is its Ed25519 signature by the
 * key built into the bot: nobody else can make the bot install a program.
 *
 * @param release      the sequence number, growing with every publication: it decides what is newer
 * @param version      the version people see, «major.minor.patch», empty in a manifest of the first numbering
 * @param commit       the source commit it was built from
 * @param committed    that commit's time (seconds since 1970; 0 = not given by an older builder)
 * @param protocolHash the game protocol version it speaks (the server's {@code VersionCommand} hash)
 * @param zip          the archive's file name next to the manifest
 * @param sha256       the archive's SHA-256, hex
 * @param size         the archive's size in bytes
 */
public record Manifest(int release, String version, String commit, String protocolHash, String zip, String sha256, long size,
                       long committed) {

    /** What people see: «1.2.0», else the sequence number. */
    public String shown() {
        return version.isBlank() ? String.valueOf(release) : version;
    }

    /** Thrown when the signature does not fit: the manifest is ignored. */
    static final class BadSignature extends GeneralSecurityException {
        private static final long serialVersionUID = 1L;

        BadSignature() {
            super("the update is not signed by the bot's key");
        }
    }

    /** Checks the signature first, then reads the manifest. */
    static Manifest verified(byte[] json, byte[] signature, String publicKey) throws GeneralSecurityException, IOException {
        PublicKey key = KeyFactory.getInstance("Ed25519")
                .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKey)));
        Signature s = Signature.getInstance("Ed25519");
        s.initVerify(key);
        s.update(json);
        if (!s.verify(signature)) {
            throw new BadSignature();
        }
        JsonNode n = new ObjectMapper().readTree(json);
        Manifest m = new Manifest(n.path("release").asInt(0), n.path("version").asText(""), n.path("commit").asText(""),
                n.path("protocolHash").asText(""), n.path("zip").asText(""), n.path("sha256").asText(""),
                n.path("size").asLong(0), n.path("committed").asLong(0));
        if (m.release <= 0 || m.zip.isEmpty() || m.zip.contains("/") || m.zip.contains("\\") || m.zip.contains("..")
                || m.sha256.length() != 64 || m.size <= 0) {
            throw new IOException("the update manifest is incomplete");
        }
        return m;
    }
}
