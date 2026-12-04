package orbit.auth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The account's Skylab as the website shows it ({@code indexInternal.es?action=internalSkylab}) — read only. The page's
 * marks are those the reference bot's plugins read (the reference plugin's SkylabBuilder, the reference plugin's SkylabSender), checked against a
 * saved page of a gb2 account on 2026-11-15; the ore stock is read from {@code view_<ore>_stock}, the plugins' pattern
 * cut the numbers short there.
 */
public final class Skylab {

    /** A module: its page name ({@code baseModule}, {@code sepromRefinery}…), level, whether it runs. */
    public record Module(String name, int level, boolean active) {
    }

    /** An ore on the Skylab: how much lies there and how much the storage holds. */
    public record Ore(String name, long amount, long capacity) {
    }

    /**
     * @param transporting the transport module is on its way (no new transport till it is back)
     * @param robots       the collectors' robots waiting to be placed, by module
     */
    public record Info(List<Module> modules, List<Ore> ores, boolean transporting, Map<String, Integer> robots,
                       long readMillis) {

        public Module module(String name) {
            return modules.stream().filter(m -> m.name().equals(name)).findFirst().orElse(null);
        }

        public Ore ore(String name) {
            return ores.stream().filter(o -> o.name().equals(name)).findFirst().orElse(null);
        }
    }

    /** The modules' order on the page, for the display. */
    public static final List<String> MODULES = List.of("baseModule", "solarModule", "storageModule", "transportModule",
            "xenoModule", "prometiumCollector", "enduriumCollector", "terbiumCollector", "prometidRefinery",
            "duraniumRefinery", "promeriumRefinery", "sepromRefinery");

    private static final Pattern LEVEL = Pattern.compile(
            "Skylab\\.showModule\\('(\\w+)'\\);\"\">[\\s\\S]+?level skylab_font_level(_inactive)?\">(\\d+)");
    private static final Pattern STOCK = Pattern.compile(
            "id=\"view_(\\w+)_stock\">\\s*<span[^>]*>[^<]*</span><br\\s*/?>\\s*([\\d,.\\s]+?)\\s*</div>");
    private static final String MAXIMAL = "id=\"view_%s_maximal\">[\\s\\S]*?maximal_number[^\"]*\">\\s*([\\d,.\\s]+?)\\s*<";
    private static final Pattern ROBOTS = Pattern.compile("(\\w+)_skylabPendingRobots.>(\\d+)<");

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(Skylab.class);

    /** The last transport sent per site (origin → wall ms), for «since the last order» in the report. */
    private static final Map<String, Long> LAST_SENT = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Pattern URIDIUM = Pattern.compile("\"balance\":\\{\"uridium\":(\\d+)");

    private final HttpSession http;
    private final String origin;
    /** Where the site's answer to each transport is kept ({@code null}: not kept). */
    private java.nio.file.Path keepDir;

    public Skylab(HttpSession http, String origin) {
        this.http = http;
        this.origin = origin;
    }

    /** One GET of the page, parsed. */
    public Info read() throws IOException {
        HttpSession.Response r = http.get(origin + "/indexInternal.es?action=internalSkylab",
                origin + "/indexInternal.es?action=internalStart");
        if (r.status() != 200) {
            throw new IOException("Skylab: HTTP " + r.status());
        }
        Info info = parse(r.body(), System.currentTimeMillis());
        if (info.modules().isEmpty() && info.ores().isEmpty()) {
            throw new IOException("Skylab: no modules on the page (wrong page or the site changed its layout)");
        }
        return info;
    }

    /** The website's ore fields of the transport form, in its order (the reference plugin's SkylabSender, OrbitHelper). */
    static final List<String> TRANSPORT_ORES = List.of("prometium", "endurium", "terbium", "prometid", "duranium",
            "xenomit", "promerium", "seprom");
    private static final Pattern TOKEN = Pattern.compile("name=\"reloadToken\"\s+value=\"([^\"]+)\"");

    /**
     * Starts the transport module: these amounts by ore name into the ship's hold, {@code fast} the quick paid one
     * ({@code mode=fast}) else the normal one. The page is read again after it: the transport must be on its way, else
     * the site refused (the answer itself is not read by the reference bot either).
     *
     * @return the page after the request
     */
    /** Keeps the site's answer to each transport sent (taken and refused alike) in this folder, tokens cut out. */
    public Skylab keepAnswersIn(java.nio.file.Path dir) {
        this.keepDir = dir;
        return this;
    }

    /** The pause between the page read and the order, ms (random within); 0 in tests. */
    static volatile long thinkMinMs = 2_000;
    static volatile long thinkMaxMs = 5_000;

    /** For tests: no pause before the order. */
    public static void noThinkPause() {
        thinkMinMs = 0;
        thinkMaxMs = 0;
    }

    private static void thinkPause() throws IOException {
        long min = thinkMinMs;
        long ms = min + (long) (java.util.concurrent.ThreadLocalRandom.current().nextDouble() * Math.max(0, thinkMaxMs - min));
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Skylab: interrupted before sending", e);
        }
    }

    public Info transport(Map<String, Long> amounts, boolean fast) throws IOException {
        String page = origin + "/indexInternal.es?action=internalSkylab";
        long readAt = System.currentTimeMillis();
        HttpSession.Response r = http.get(page, origin + "/indexInternal.es?action=internalStart");
        long readMs = System.currentTimeMillis() - readAt;
        Matcher t = TOKEN.matcher(r.body());
        if (!t.find()) {
            throw new IOException("Skylab: no form token on the page");
        }
        if (r.body().contains("progress_timer_transportModule")) {
            throw new IOException("Skylab: transport still on the way");
        }
        Map<String, String> form = new LinkedHashMap<>();
        form.put("reloadToken", t.group(1));
        form.put("action", "internalSkylab");
        form.put("subaction", "startTransport");
        form.put("mode", fast ? "fast" : "normal");
        form.put("construction", "TRANSPORT_MODULE");
        for (String ore : TRANSPORT_ORES) {
            form.put("count_" + ore, String.valueOf(Math.max(0, amounts.getOrDefault(ore, 0L))));
        }
        // a person reads the page before pressing «Send»: the order used to leave 0 ms after the page, and the site
        // refused a visit's every order now and then (2026-12-02: 23 of 36 on gb2, no word why)
        thinkPause();
        long postAt = System.currentTimeMillis();
        Long last = LAST_SENT.put(origin, postAt);
        HttpSession.Response sent = http.postForm(origin + "/indexInternal.es", form, page);
        long postMs = System.currentTimeMillis() - postAt;
        if (sent.status() >= 400) {
            throw new IOException("Skylab: HTTP " + sent.status() + " on send");
        }
        Info before = parse(r.body(), System.currentTimeMillis());
        String afterBody = http.get(page, page).body();
        Info after = parse(afterBody, System.currentTimeMillis());
        // the quick one lands at once, no transport on its way after it (live 2026-11-16 on gb2: 2 997 promerium came,
        // the visit took it for a refusal): taken when the ore left the storage
        boolean left = amounts.entrySet().stream().anyMatch(e -> e.getValue() > 0 && before.ore(e.getKey()) != null
                && after.ore(e.getKey()) != null && after.ore(e.getKey()).amount() < before.ore(e.getKey()).amount());
        String report = report(amounts, fast, readMs, postAt - readAt - readMs, postMs, last == null ? -1 : postAt - last,
                sent, before, after, uridium(r.body()), uridium(afterBody));
        boolean taken = after.transporting() || left;
        log.info("Skylab: order {} — {}", taken ? "accepted" : "NOT accepted", report);
        if (taken) { // a refused one's answer is kept by its caller (skylab-refused-*)
            keep("sent", sent.body());
        }
        if (!taken) {
            String why = siteMessage(sent.body());
            throw new Refused("Skylab: after sending the transport is not on the way — the site did not accept it (" + amounts + ")"
                    + (why.isEmpty() ? "" : "; site: «" + why + "»"), sent.body());
        }
        return after;
    }

    /**
     * One line on a transport sent, to tell the taken ones from the refused (2026-12-01: the site refused quick ones
     * silently, with no word on the page): the times of the page read and the order, since the last order, the answer
     * (status, the page it ended on after redirects), the transport and the stock before and after, the uridium.
     */
    static String report(Map<String, Long> amounts, boolean fast, long readMs, long thinkMs, long postMs, long sinceLastMs,
                         HttpSession.Response sent, Info before, Info after, long uriBefore, long uriAfter) {
        StringBuilder b = new StringBuilder();
        b.append(amounts).append(fast ? " urgent" : " normal");
        b.append("; page read ").append(readMs).append(" ms, before sending ").append(thinkMs).append(" ms, sending ")
                .append(postMs).append(" ms");
        b.append("; since last order ").append(sinceLastMs < 0 ? "— (first since start)" : sinceLastMs / 1000 + " s");
        String path = sent.url() == null ? "?" : sent.url().getRawPath()
                + (sent.url().getRawQuery() == null ? "" : "?" + sent.url().getRawQuery());
        b.append("; answer HTTP ").append(sent.status()).append(" ").append(path);
        b.append("; transport on the way ").append(before.transporting() ? "yes" : "no").append(" → ")
                .append(after.transporting() ? "yes" : "no");
        amounts.forEach((ore, n) -> {
            if (n > 0) {
                Ore o0 = before.ore(ore);
                Ore o1 = after.ore(ore);
                b.append("; storage ").append(ore).append(" ").append(o0 == null ? "?" : o0.amount()).append(" → ")
                        .append(o1 == null ? "?" : o1.amount());
            }
        });
        b.append("; uridium ").append(uriBefore < 0 ? "?" : uriBefore).append(" → ").append(uriAfter < 0 ? "?" : uriAfter);
        return b.toString();
    }

    /** The account's uridium in the page's {@code User.Parameters}, {@code -1} when not found. */
    static long uridium(String body) {
        Matcher m = body == null ? null : URIDIUM.matcher(body);
        return m != null && m.find() ? Long.parseLong(m.group(1)) : -1;
    }

    /** The page with its tokens cut out (form tokens, sessions), for keeping on disk. */
    public static String clean(String page) {
        return page.replaceAll("(?i)(name=\"reloadToken\"\\s+value=\")[^\"]*", "$1…")
                .replaceAll("(?i)(dosid|sid|sessionid|session|reloadtoken|token|auth)([\"'=:\\s]+)[A-Za-z0-9%._\\-]{6,}",
                        "$1$2…");
    }

    /** How many answers of taken transports are kept. */
    static final int KEEP_ANSWERS = 30;

    private void keep(String kind, String body) {
        if (keepDir == null || body == null) {
            return;
        }
        try {
            java.nio.file.Files.createDirectories(keepDir);
            java.nio.file.Path f = keepDir.resolve("skylab-" + kind + "-" + java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".html");
            java.nio.file.Files.writeString(f, clean(body));
            try (var files = java.nio.file.Files.list(keepDir)) { // the last KEEP_ANSWERS only
                List<java.nio.file.Path> old = files.filter(x -> x.getFileName().toString().startsWith("skylab-" + kind + "-"))
                        .sorted().toList();
                for (int i = 0; i < old.size() - KEEP_ANSWERS; i++) {
                    java.nio.file.Files.deleteIfExists(old.get(i));
                }
            }
        } catch (IOException | RuntimeException e) {
            // kept for comparing only: the log has the report
        }
    }

    /** A transport the site did not take; {@code page} its answer to the request. */
    public static final class Refused extends IOException {
        private final transient String page;

        public Refused(String message, String page) {
            super(message);
            this.page = page;
        }

        public String page() {
            return page;
        }
    }

    private static final Pattern MESSAGE = Pattern.compile(
            "(?is)class=\"[^\"]*(?:error|failure|warning|alert|message|notice)[^\"]*\"[^>]*>(.*?)</(?:div|span|p|td|li)>");

    /** The site's word on a refused request (its error or notice box), plain text, short; empty when none is found. */
    static String siteMessage(String body) {
        if (body == null) {
            return "";
        }
        Matcher m = MESSAGE.matcher(body);
        while (m.find()) {
            String text = m.group(1).replaceAll("(?s)<[^>]+>", " ").replace("&nbsp;", " ").replaceAll("\\s+", " ").trim();
            if (!text.isEmpty()) {
                return text.length() > 200 ? text.substring(0, 200) + "…" : text;
            }
        }
        return "";
    }

    /** The page's modules, ores, transport and robots; whatever is missing is left out. */
    public static Info parse(String html, long readMillis) {
        Map<String, Module> modules = new LinkedHashMap<>();
        Matcher m = LEVEL.matcher(html);
        while (m.find()) {
            modules.putIfAbsent(m.group(1), new Module(m.group(1), Integer.parseInt(m.group(3)), m.group(2) == null));
        }
        List<Module> ordered = new ArrayList<>();
        for (String name : MODULES) {
            if (modules.containsKey(name)) {
                ordered.add(modules.remove(name));
            }
        }
        ordered.addAll(modules.values());
        List<Ore> ores = new ArrayList<>();
        Matcher s = STOCK.matcher(html);
        while (s.find()) {
            String ore = s.group(1);
            Matcher max = Pattern.compile(String.format(MAXIMAL, Pattern.quote(ore))).matcher(html);
            ores.add(new Ore(ore, number(s.group(2)), max.find() ? number(max.group(1)) : -1));
        }
        Map<String, Integer> robots = new LinkedHashMap<>();
        Matcher r = ROBOTS.matcher(html);
        while (r.find()) {
            robots.put(r.group(1), Integer.parseInt(r.group(2)));
        }
        return new Info(List.copyOf(ordered), List.copyOf(ores), html.contains("progress_timer_transportModule"),
                Map.copyOf(robots), readMillis);
    }

    /** {@code 16,732,917} → 16732917 (the site's thousands' separators, whatever they are). */
    static long number(String s) {
        String digits = s.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? -1 : Long.parseLong(digits);
    }
}
