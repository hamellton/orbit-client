package orbit.protocol;

import orbit.protocol.gen.ProtocolVersion;
import orbit.protocol.gen.VersionCommand;

/**
 * The game server rejected our protocol hash: the game was updated and the packet classes
 * must be regenerated.
 */
public class ProtocolOutdatedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** What the account shows: the game changed, the bot needs its update (made by the bot's maintainer, not the user). */
    public static final String MESSAGE = "The game was updated: this bot version does not support it yet — the bot needs an update";

    private final String serverVersion;

    /** The protocol version the game server asked for last, {@code null} = none yet (the bot's updater looks for it). */
    private static volatile String lastServerVersion;

    public ProtocolOutdatedException(String serverVersion) {
        super(MESSAGE);
        this.serverVersion = serverVersion;
        lastServerVersion = serverVersion;
    }

    /** The protocol version a game server asked for last, {@code null} = none since the start. */
    public static String lastServerVersion() {
        return lastServerVersion;
    }

    public String serverVersion() {
        return serverVersion;
    }

    /** For the log: which client build the bot was made for and what the server answered. */
    public String details() {
        return "the bot is built for client build " + ProtocolVersion.BUILD + " (hash " + ProtocolVersion.VERSION_HASH
                + "), the server answered «" + serverVersion + "»";
    }

    /** Throws if the server's answer to {@code VersionRequest} says our protocol is outdated. */
    public static void check(VersionCommand answer) {
        if (!answer.equal) {
            throw new ProtocolOutdatedException(answer.version);
        }
    }
}
