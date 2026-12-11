package orbit.app.gui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The game's own minimap pictures ({@code spacemap/graphics/minimaps/minimap-<map>-700.jpg} on the game
 * CDN, 700×436 like the maps' 21000×13100), downloaded once into {@code local/minimaps/} and kept in
 * memory. Loading never blocks painting: the first call starts a download and returns {@code null}.
 * A picture missing on disk comes through the network way of the account whose map is drawn: its proxy, or directly
 * for an account without one (its own address anyway); never through no known way (then only what is on disk).
 */
public final class MinimapBackgrounds {

    private static final Logger log = LoggerFactory.getLogger(MinimapBackgrounds.class);

    static final String URL = "https://darkorbit-22.bpsecure.com/spacemap/graphics/minimaps/minimap-%d-700.jpg";
    static final Path DIR = Path.of("local", "minimaps");

    private static final Map<Integer, Optional<BufferedImage>> CACHE = new ConcurrentHashMap<>();
    private static final Set<Integer> LOADING = ConcurrentHashMap.newKeySet();
    private static final java.util.List<Runnable> ON_LOADED = new java.util.concurrent.CopyOnWriteArrayList<>();
    /** A way of a started account for the windows tied to no account (the config's zones): a proxied one first. */
    private static volatile java.net.ProxySelector anyProxied;
    private static volatile java.net.ProxySelector anyDirect;

    private MinimapBackgrounds() {
    }

    /**
     * A started account's network way ({@code HttpClient.Builder.NO_PROXY} for one without a proxy), kept for the
     * pictures of windows tied to no account.
     */
    public static void knownWay(java.net.ProxySelector way, boolean proxied) {
        if (proxied) {
            if (anyProxied == null) {
                anyProxied = way;
            }
        } else if (anyDirect == null) {
            anyDirect = way;
        }
    }

    /** Called (on a background thread) when a picture has arrived, e.g. to repaint. */
    public static Runnable onLoaded(Runnable r) {
        ON_LOADED.add(r);
        return () -> ON_LOADED.remove(r);
    }

    /**
     * The picture of the map for a window tied to no account: downloaded through a started account's way (a proxied one
     * first), from disk only while none has started.
     */
    public static BufferedImage get(int mapId) {
        java.net.ProxySelector way = anyProxied;
        return get(mapId, way != null ? way : anyDirect);
    }

    /**
     * The picture of the map, or {@code null} while it loads or when the game has none.
     *
     * @param way the network way of the account whose map is drawn ({@code null}: not known yet — disk only)
     */
    public static BufferedImage get(int mapId, java.net.ProxySelector way) {
        if (mapId <= 0) {
            return null;
        }
        Optional<BufferedImage> known = CACHE.get(mapId);
        if (known != null) {
            return known.orElse(null);
        }
        if (way == null && !Files.exists(file(mapId))) {
            return null; // no way to download it yet; asked again on a later paint
        }
        if (LOADING.add(mapId)) {
            Thread.ofVirtual().name("minimap-" + mapId).start(() -> {
                CACHE.put(mapId, Optional.ofNullable(load(mapId, way)));
                ON_LOADED.forEach(Runnable::run);
            });
        }
        return null;
    }

    /** The picture the client shows: another map's for some (the escort maps all 430's — 431's is a 404). */
    private static Path file(int map) {
        return DIR.resolve(orbit.world.maps.MapCatalog.bundled().minimapPicture(map) + ".jpg");
    }

    private static BufferedImage load(int map, java.net.ProxySelector way) {
        int mapId = orbit.world.maps.MapCatalog.bundled().minimapPicture(map);
        Path file = file(map);
        try {
            if (!Files.exists(file)) {
                if (way == null) {
                    return null;
                }
                HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
                        .followRedirects(HttpClient.Redirect.NORMAL).proxy(way).build();
                HttpResponse<byte[]> r = http.send(HttpRequest.newBuilder(URI.create(String.format(URL, mapId)))
                        .timeout(Duration.ofSeconds(20)).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
                String type = r.headers().firstValue("content-type").orElse("");
                if (r.statusCode() != 200 || !type.startsWith("image/")) {
                    log.debug("Minimap background {} none ({})", mapId, r.statusCode());
                    return null;
                }
                Files.createDirectories(DIR);
                Path tmp = DIR.resolve(mapId + ".jpg.tmp");
                Files.write(tmp, r.body());
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return ImageIO.read(file.toFile());
        } catch (IOException e) {
            log.debug("Minimap background {} cannot load: {}", mapId, e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
