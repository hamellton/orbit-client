package orbit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PilotNameTest {

    private HttpServer server;
    private final List<String> posts = new ArrayList<>();
    private String answer = "{\"status\":\"OK\",\"message\":\"Имя изменено\"}";

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/indexInternal.es", this::internal);
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void internal(HttpExchange ex) throws IOException {
        String body;
        if ("POST".equals(ex.getRequestMethod())) {
            posts.add(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            body = answer;
        } else {
            body = "<div id=\"changeUsername\">ИЗМЕНИТЬ</div><script>subAction: 'changeUsername'</script>";
        }
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(200, b.length);
        ex.getResponseBody().write(b);
        ex.close();
    }

    private PilotName pilot() {
        return new PilotName(new HttpSession("test", Proxy.NO_PROXY),
                "http://127.0.0.1:" + server.getAddress().getPort()).noThinkPause();
    }

    @Test
    void theNameIsSentAsThePilotSheetsButtonDoes() throws IOException {
        PilotName.Result r = pilot().change("Nova Pilot");
        assertTrue(r.ok());
        assertEquals("Имя изменено", r.message());
        assertEquals(List.of("action=internalPilotSheet&subAction=changeUsername&userName=Nova+Pilot"), posts);
    }

    @Test
    void theSitesRefusalComesBackInItsWords() throws IOException {
        answer = "{\"status\":\"ERROR\",\"message\":\"<b>Имя</b> уже занято\"}";
        PilotName.Result r = pilot().change("Taken");
        assertFalse(r.ok());
        assertEquals("Имя уже занято", r.message());
    }

    @Test
    void aBadNameIsNotSent() {
        assertNotNull(PilotName.invalid(""));
        assertNotNull(PilotName.invalid(" Pilot"));
        assertNotNull(PilotName.invalid("a".repeat(21)));
        assertNull(PilotName.invalid("a".repeat(20)));
        assertThrows(IllegalArgumentException.class, () -> pilot().change("a".repeat(21)));
        assertTrue(posts.isEmpty());
    }
}
