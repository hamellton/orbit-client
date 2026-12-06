package orbit.auth;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Minimal HTTP client for one account: its own cookie store, optional proxy, gzip and
 * manual redirect handling (so cookies set on every hop are kept, across hosts).
 *
 * <p>Not thread-safe; one instance per account.
 */
public final class HttpSession {

    private static final Logger log = LoggerFactory.getLogger(HttpSession.class);
    private static final int MAX_REDIRECTS = 10;
    private static final int TIMEOUT_MS = 30_000;

    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
    private final Proxy proxy;
    private String userAgent;

    /** One finished response after following redirects. */
    public record Response(int status, URI url, Map<String, List<String>> headers, String body) {
    }

    /**
     * @param proxy {@link Proxy#NO_PROXY}, or the account's route ({@code ProxyRoute.httpProxy()}: a local
     *              relay without a login, which does the real proxy's login itself)
     */
    public HttpSession(String userAgent, Proxy proxy) {
        this.userAgent = userAgent;
        this.proxy = proxy;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Response get(String url) throws IOException {
        return execute(URI.create(url), "GET", null, null);
    }

    public Response get(String url, String referer) throws IOException {
        return execute(URI.create(url), "GET", null, referer);
    }

    public Response postForm(String url, Map<String, String> form, String referer) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : form.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append('&');
            }
            sb.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)).append('=')
                    .append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
        }
        return execute(URI.create(url), "POST", sb.toString().getBytes(StandardCharsets.UTF_8), referer);
    }

    /**
     * A form POST as the site's own pages send it by jQuery's {@code $.ajax}: {@code X-Requested-With: XMLHttpRequest},
     * a JSON {@code Accept} and the form's charset. The shop's purchases go so (2026-12-06: every drone formation
     * purchase answered 500 with an empty body while sent as a plain form, the same fields as the page's).
     */
    public Response postAjax(String url, Map<String, String> form, String referer) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : form.entrySet()) {
            if (!sb.isEmpty()) {
                sb.append('&');
            }
            sb.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)).append('=')
                    .append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
        }
        return execute(URI.create(url), "POST", sb.toString().getBytes(StandardCharsets.UTF_8), referer, true);
    }

    /** Value of a cookie for the given URL, or {@code null}. */
    public String cookie(String url, String name) {
        for (HttpCookie c : cookies.getCookieStore().get(URI.create(url))) {
            if (c.getName().equals(name)) {
                return c.getValue();
            }
        }
        return null;
    }

    /** Adds a cookie as if the server at {@code url} had set it (e.g. a saved {@code dosid}). */
    public void setCookie(String url, String name, String value) {
        URI uri = URI.create(url);
        HttpCookie c = new HttpCookie(name, value);
        c.setPath("/");
        c.setDomain(uri.getHost());
        c.setVersion(0);
        cookies.getCookieStore().add(uri, c);
    }

    private Response execute(URI uri, String method, byte[] body, String referer) throws IOException {
        return execute(uri, method, body, referer, false);
    }

    private Response execute(URI uri, String method, byte[] body, String referer, boolean ajax) throws IOException {
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            HttpURLConnection conn = (HttpURLConnection) uri.toURL().openConnection(proxy);
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestMethod(method);
            conn.setRequestProperty("User-Agent", userAgent);
            conn.setRequestProperty("Accept", ajax ? "application/json, text/javascript, */*; q=0.01"
                    : "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            if (ajax) {
                conn.setRequestProperty("X-Requested-With", "XMLHttpRequest");
            }
            conn.setRequestProperty("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.8");
            conn.setRequestProperty("Accept-Encoding", "gzip, deflate");
            if (referer != null) {
                conn.setRequestProperty("Referer", referer);
            }
            String cookieHeader = cookieHeader(uri);
            if (!cookieHeader.isEmpty()) {
                conn.setRequestProperty("Cookie", cookieHeader);
            }
            if (body != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", ajax ? "application/x-www-form-urlencoded; charset=UTF-8"
                        : "application/x-www-form-urlencoded");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body);
                }
            }

            int status = conn.getResponseCode();
            Map<String, List<String>> headers = conn.getHeaderFields();
            cookies.put(uri, headers);

            String location = conn.getHeaderField("Location");
            // host and path only: queries may carry dosid or one-time tokens
            log.debug("HTTP {} {}{} -> {}", method, uri.getHost(), uri.getPath(), status);
            if (System.getenv("ORBIT_HTTP_TRACE") != null) {
                log.debug("  query keys: {}", uri.getRawQuery() == null ? "" : uri.getRawQuery().replaceAll("=[^&]*", ""));
                log.debug("  sent cookies: {}", cookieHeader.replaceAll("=[^;]*", ""));
                if (location != null && location.contains("loginError")) {
                    log.debug("  loginError: {}", location.replaceAll(".*loginError=([^&]*).*", "$1"));
                }
                log.debug("  location: {}", location == null ? "" : location.replaceAll("=[^&]*", "=…"));
                for (String sc : headers.getOrDefault("Set-Cookie", List.of())) {
                    log.debug("  set-cookie: {}", sc.replaceFirst("=[^;]*", "=…"));
                }
            }
            if (status >= 300 && status < 400 && location != null) {
                drain(conn);
                referer = uri.toString();
                uri = uri.resolve(location);
                if (status != 307 && status != 308) {
                    method = "GET";
                    body = null;
                }
                continue;
            }
            return new Response(status, uri, headers, readBody(conn));
        }
        throw new IOException("too many redirects");
    }

    /**
     * Builds the {@code Cookie} header as browsers do: {@code name=value; name=value}.
     *
     * <p>{@link CookieManager#get} cannot be used: a single {@code Set-Cookie} with {@code Max-Age}
     * (the CDN's {@code acw_tc}) makes it switch to RFC 2965 output with {@code $Version}, quoted
     * values and {@code $Path}, and the site then reads {@code dosid} with the quotes and rejects it.
     */
    String cookieHeader(URI uri) {
        String path = uri.getPath() == null || uri.getPath().isEmpty() ? "/" : uri.getPath();
        boolean https = "https".equalsIgnoreCase(uri.getScheme());
        StringJoiner header = new StringJoiner("; ");
        for (HttpCookie c : cookies.getCookieStore().get(uri)) {
            if (c.hasExpired() || (c.getSecure() && !https) || !pathMatches(path, c.getPath())) {
                continue;
            }
            header.add(c.getName() + "=" + c.getValue());
        }
        return header.toString();
    }

    private static boolean pathMatches(String requestPath, String cookiePath) {
        if (cookiePath == null || cookiePath.isEmpty() || cookiePath.equals("/")) {
            return true;
        }
        return requestPath.equals(cookiePath) || requestPath.startsWith(cookiePath.endsWith("/") ? cookiePath : cookiePath + "/");
    }

    private static String readBody(HttpURLConnection conn) throws IOException {
        InputStream raw = conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream();
        if (raw == null) {
            return "";
        }
        String enc = String.valueOf(conn.getContentEncoding()).toLowerCase();
        try (InputStream in = enc.contains("gzip") ? new GZIPInputStream(raw)
                : enc.contains("deflate") ? new InflaterInputStream(raw) : raw) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            in.transferTo(out);
            return out.toString(StandardCharsets.UTF_8);
        }
    }

    private static void drain(HttpURLConnection conn) {
        try (InputStream in = conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            if (in != null) {
                in.transferTo(OutputStream.nullOutputStream());
            }
        } catch (IOException ignored) {
            // the body of a redirect is irrelevant
        }
    }
}
