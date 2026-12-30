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
    // Read the releases list and compare version numbers ourselves. GitHub's
    // /releases/latest pointer can temporarily point at an older release when
    // overlapping CI jobs finish out of order.
    private static final URI RELEASES_API = URI.create(
            "https://api.github.com/repos/mwuwuhxhs/Mod/releases?per_page=50");
    private static final URI RELEASE_INFO = URI.create(
            "https://github.com/mwuwuhxhs/Mod/releases/latest/download/latest.json");
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static volatile String status = "Нажмите кнопку ниже для проверки";
    private static volatile String action = "Проверить обновления";
    private static volatile String latestVersion = "";
    private static volatile boolean updateAvailable;

    private CosmeticUpdater() {}

    public static String status() { return status; }
    public static String actionLabel() { return action; }

    public static void checkForUpdates() {
        if (!RUNNING.compareAndSet(false, true)) {
            status = "Проверка уже выполняется...";
            return;
        }
        action = "Проверка...";
        status = "Подключаюсь к GitHub и проверяю версию...";
        CompletableFuture.runAsync(() -> {
            try {
                String version;
                try {
                    version = newestReleaseVersion(requestText(RELEASES_API));
                } catch (Exception apiError) {
                    version = null;
                }
                if (version == null || version.isBlank()) {
                    String json = requestText(RELEASE_INFO);
                    version = jsonValue(json, "version");
                }
                if (version == null || version.isBlank()) throw new IOException("Version info is missing");
                latestVersion = version.replaceFirst("^[vV]", "");
                String installed = installedVersion();
                updateAvailable = compareVersions(latestVersion, installed) > 0;
                status = updateAvailable
                        ? "Доступна версия " + latestVersion + " (установлена " + installed + ")"
                        : "Установлена последняя версия: " + installed;
                action = updateAvailable ? "Установить обновление" : "Проверить ещё раз";
            } catch (Exception e) {
                status = "Ошибка проверки: " + message(e);
                action = "Повторить проверку";
            } finally {
                RUNNING.set(false);
            }
        });
    }

    private static String newestReleaseVersion(String json) throws IOException {
        Matcher matcher = Pattern.compile("\\\"tag_name\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(json);
        String newest = null;
        while (matcher.find()) {
            String tag = matcher.group(1);
            if (tag.startsWith("v") || tag.startsWith("V")) tag = tag.substring(1);
            if (newest == null || compareVersions(tag, newest) > 0) newest = tag;
        }
        if (newest == null) throw new IOException("No published release tags found");
        return newest;
    }

    public static void performAction() {
        if (updateAvailable) installLatest();
        else checkForUpdates();
    }

    public static void installLatest() {
        if (!updateAvailable) {
            checkForUpdates();
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) {
            status = "Загрузка уже выполняется...";
            return;
        }
        action = "Загрузка...";
        status = "Скачиваю версию " + latestVersion + "...";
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
                URI downloadUri = URI.create("https://github.com/mwuwuhxhs/Mod/releases/download/v"
                        + latestVersion + "/visualcosmetics.jar");
                HttpRequest request = HttpRequest.newBuilder(downloadUri)
                        .timeout(Duration.ofMinutes(2)).header("User-Agent", "VisualCosmetics-Updater").GET().build();
                HttpResponse<Path> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
                        .followRedirects(HttpClient.Redirect.NORMAL).build()
                        .send(request, HttpResponse.BodyHandlers.ofFile(temporary));
                if (response.statusCode() != 200 || Files.size(temporary) < 1024)
                    throw new IOException("GitHub returned an invalid JAR (HTTP " + response.statusCode() + ")");
                Files.move(temporary, installedJar, StandardCopyOption.REPLACE_EXISTING);
                temporary = null;
                updateAvailable = false;
                status = "Версия " + latestVersion + " загружена. Перезапустите Minecraft.";
                action = "Проверить ещё раз";
            } catch (Exception e) {
                status = "Ошибка загрузки: " + message(e);
                action = "Повторить проверку";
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
                .header("User-Agent", "VisualCosmetics-Updater")
                .header("Accept", "application/vnd.github+json")
                .GET().build();
        HttpResponse<String> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL).build()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("GitHub HTTP " + response.statusCode());
        return response.body();
    }

    private static String jsonValue(String json, String key) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(json);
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
