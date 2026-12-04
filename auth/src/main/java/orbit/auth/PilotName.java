package orbit.auth;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The pilot's name in the game, changed on the website as the pilot sheet does it (recon 2026-12-02 on int1, the page
 * {@code indexInternal.es?action=internalPilotSheet}, «ИЗМ. ПРОФИЛЬ» → «Имя пилота» → «ИЗМЕНИТЬ»): the page's own script
 * posts {@code action=internalPilotSheet, subAction=changeUsername, userName=<name>} to {@code indexInternal.es} and shows
 * the answer {@code {"status": "OK" | …, "message": …}}. The field takes 20 characters at most. Free of charge; the site
 * allows a change every 48 hours or so (the game's forum) and refuses a name taken — its message says why.
 */
public final class PilotName {

    /** The page's field: {@code maxlength="20"}. */
    public static final int MAX_LENGTH = 20;

    static final String PAGE = "/indexInternal.es?action=internalPilotSheet";

    /** The site's answer: changed or not, and its own words. */
    public record Result(boolean ok, String message) {
    }

    private final HttpSession http;
    private final String origin;
    /** A person's look at the form before pressing (ms); 0 in tests. */
    long thinkMinMs = 2_000;
    long thinkMaxMs = 5_000;

    public PilotName(HttpSession http, String origin) {
        this.http = http;
        this.origin = origin;
    }

    PilotName noThinkPause() {
        thinkMinMs = 0;
        thinkMaxMs = 0;
        return this;
    }

    /** Why a name cannot be sent at all ({@code null}: it can). */
    public static String invalid(String name) {
        if (name == null || name.isBlank()) {
            return "the name is empty";
        }
        if (!name.equals(name.strip())) {
            return "spaces at the start or end";
        }
        if (name.length() > MAX_LENGTH) {
            return "longer than " + MAX_LENGTH + " characters";
        }
        return null;
    }

    /** Opens the pilot sheet, then sends the new name as its button does; the site's answer. */
    public Result change(String name) throws IOException {
        String why = invalid(name);
        if (why != null) {
            throw new IllegalArgumentException(why);
        }
        String page = origin + PAGE;
        HttpSession.Response r = http.get(page, origin + "/indexInternal.es?action=internalStart");
        if (r.status() != 200) {
            throw new IOException("pilot profile: HTTP " + r.status());
        }
        if (!r.body().contains("changeUsername")) {
            throw new IOException("the pilot profile page has no name change");
        }
        pause();
        Map<String, String> form = new LinkedHashMap<>();
        form.put("action", "internalPilotSheet");
        form.put("subAction", "changeUsername");
        form.put("userName", name);
        HttpSession.Response sent = http.postForm(origin + "/indexInternal.es", form, page);
        if (sent.status() != 200) {
            throw new IOException("name change: HTTP " + sent.status());
        }
        return parse(sent.body());
    }

    static Result parse(String body) throws IOException {
        com.fasterxml.jackson.databind.JsonNode n;
        try {
            n = JSON.readTree(body == null ? "" : body.strip());
        } catch (com.fasterxml.jackson.core.JacksonException e) {
            throw new IOException("name change: the site did not reply with JSON");
        }
        if (n == null || !n.has("status")) {
            throw new IOException("name change: no status in the site's answer");
        }
        String message = n.path("message").asText("").replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").strip();
        return new Result("OK".equalsIgnoreCase(n.path("status").asText()), message);
    }

    private void pause() throws IOException {
        long ms = thinkMinMs + (long) (java.util.concurrent.ThreadLocalRandom.current().nextDouble()
                * Math.max(0, thinkMaxMs - thinkMinMs));
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("name change interrupted", e);
        }
    }

    private static final com.fasterxml.jackson.databind.ObjectMapper JSON = new com.fasterxml.jackson.databind.ObjectMapper();
}
