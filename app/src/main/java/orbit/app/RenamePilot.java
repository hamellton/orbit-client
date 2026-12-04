package orbit.app;

import java.nio.file.Path;
import orbit.auth.AccountLogin;
import orbit.auth.AuthClient;
import orbit.auth.GameSession;
import orbit.auth.HttpSession;
import orbit.auth.PilotName;
import orbit.auth.proxy.ProxyRoute;
import orbit.secrets.MasterPassword;
import orbit.secrets.Vault;

/**
 * A tool: the pilot's name in the game changed on the website for an account, as the account tab's «In-game name…» does
 * ({@link PilotName}), without the window. Usage: {@code RenamePilot <account> <name> [<name if the first is refused> …]}
 * with {@code ORBIT_MASTER_PASSWORD} set or asked. The names are tried in turn until the site takes one; each answer is
 * printed.
 */
public final class RenamePilot {

    private RenamePilot() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("RenamePilot <account> <name> [spare name …]");
            System.exit(2);
        }
        String account = args[0];
        Vault vault = Vault.open(Path.of("local/vault.bin"), MasterPassword.obtain(false));
        orbit.secrets.Account a = vault.get(OrbitMain.loginOf(account));
        if (a == null) {
            System.err.println("Account is not in the vault: " + account);
            System.exit(1);
        }
        var spec = a.proxySpec();
        try (ProxyRoute route = spec.direct() ? ProxyRoute.none() : ProxyRoute.of(spec)) {
            route.verify();
            AuthClient auth = new AuthClient(new HttpSession("", route.httpProxy()), AuthClient.Endpoints.production());
            GameSession session = new AccountLogin(auth, vault, OrbitMain.loginOf(account), OrbitMain.serverOf(account))
                    .login();
            PilotName pilot = new PilotName(auth.http(), session.host());
            for (int i = 1; i < args.length; i++) {
                String name = args[i];
                PilotName.Result r = pilot.change(name);
                System.out.println(account + " → «" + name + "»: " + (r.ok() ? "OK" : "refused") + " — " + r.message());
                if (r.ok()) {
                    return;
                }
                Thread.sleep(4_000 + new java.util.Random().nextInt(4_000));
            }
            System.exit(3);
        }
    }
}
