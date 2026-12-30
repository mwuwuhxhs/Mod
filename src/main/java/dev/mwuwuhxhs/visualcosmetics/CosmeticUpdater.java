package dev.mwuwuhxhs.visualcosmetics;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CosmeticUpdater {
    private static final URI RELEASE_API = URI.create(
            "https://api.github.com/repos/mwuwuhxhs/Mod/releases/latest");
    private static final URI RELEASE_INFO = URI.create(
            "https://github.com/mwuwuhxhs/Mod/releases/latest/download/latest.json");
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static volatile String status = "Press to check for updates";
    private static volatile String action = "Check for updates";
    private static volatile String latestVersion = "";
    private static volatile boolean updateAvailable;

    private CosmeticUpdater() {}

    public static String status() { return status; }
    public static String actionLabel() { return action; }

    public static void checkForUpdates() {
        if (!RUNNING.compareAndSet(false, true)) return;
        action = "Checking...";
        status = "Checking GitHub for a newer version...";
        CompletableFuture.runAsync(() -> {
            try {
                String version;
                try {
                    String release = requestText(RELEASE_API);
                    version = jsonValue(release, "tag_name");
                    if (version != null) version = version.replaceFirst("^[vV]", "");
                } catch (Exception apiError) {
                    version = null;
                }
                if (version == null || version.isBlank()) {
                    String json = requestText(RELEASE_INFO);
                    version = jsonValue(json, "version");
                }
                if (version == null || version.isBlank()) throw new IOException("Version info is missing");
                latestVersion = version;
                String installed = installedVersion();
                updateAvailable = compareVersions(version, installed) > 0;
                status = updateAvailable
                        ? "Update available: " + installed + " -> " + version
                        : "Latest version installed: " + installed;
                action = updateAvailable ? "Download update" : "Check again";
            } catch (Exception e) {
                status = "Version check failed: " + message(e);
                action = "Retry check";
            } finally {
                RUNNING.set(false);
            }
        });
    }

    public static void installLatest() {
        if (!updateAvailable) {
            checkForUpdates();
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) return;
        action = "Downloading...";
        status = "Downloading version " + latestVersion + "...";
        CompletableFuture.runAsync(() -> {
            Path temporary = null;
            try {
                ModContainer container = FabricLoader.getInstance().getModContainer("visualcosmetics")
                        .orElseThrow(() -> new IOException("Cannot locate installed mod"));
                Path installedJar = container.getOrigin().getPaths().stream()
                        .filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".jar"))
                        .findFirst().orElseThrow(() -> new IOException("Installed mod JAR not found"));

                temporary = Files.createTempFile(installedJar.getParent(), "visualcosmetics-", ".download");
                HttpRequest request = HttpRequest.newBuilder(URI.create(
                        "https://github.com/mwuwuhxhs/Mod/releases/latest/download/visualcosmetics.jar"))
                        .timeout(Duration.ofMinutes(2)).header("User-Agent", "VisualCosmetics-Updater").GET().build();
                HttpResponse<Path> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
                        .followRedirects(HttpClient.Redirect.NORMAL).build()
                        .send(request, HttpResponse.BodyHandlers.ofFile(temporary));
                if (response.statusCode() != 200 || Files.size(temporary) < 1024)
                    throw new IOException("GitHub returned an invalid JAR (HTTP " + response.statusCode() + ")");
                Files.move(temporary, installedJar, StandardCopyOption.REPLACE_EXISTING);
                temporary = null;
                updateAvailable = false;
                status = "Version " + latestVersion + " installed. Restart Minecraft.";
                action = "Check again";
            } catch (Exception e) {
                status = "Download failed: " + message(e);
                action = "Retry check";
            } finally {
                if (temporary != null) try { Files.deleteIfExists(temporary); } catch (IOException ignored) {}
                RUNNING.set(false);
            }
        });
    }

    private static String installedVersion() throws IOException {
        ModContainer mod = FabricLoader.getInstance().getModContainer("visualcosmetics")
                .orElseThrow(() -> new IOException("Cannot read installed mod version"));
        return mod.getMetadata().getVersion().getFriendlyString();
    }

    private static String requestText(URI uri) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30))
                .header("User-Agent", "VisualCosmetics-Updater").GET().build();
        HttpResponse<String> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL).build()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("GitHub HTTP " + response.statusCode());
        return response.body();
    }

    private static String jsonValue(String json, String key) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static int compareVersions(String a, String b) {
        String[] x = a.replaceFirst("^[vV]", "").split("[.+-]");
        String[] y = b.replaceFirst("^[vV]", "").split("[.+-]");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? numeric(x[i]) : 0;
            int q = i < y.length ? numeric(y[i]) : 0;
            if (p != q) return Integer.compare(p, q);
        }
        return 0;
    }

    private static int numeric(String value) {
        try { return Integer.parseInt(value); } catch (NumberFormatException ignored) { return 0; }
    }

    private static String message(Exception e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}
