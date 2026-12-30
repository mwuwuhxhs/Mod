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

public final class CosmeticUpdater {
    private static final URI LATEST_JAR = URI.create(
            "https://github.com/mwuwuhxhs/Mod/releases/download/latest/visualcosmetics.jar");
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static volatile String status = "Ready to check for updates";

    private CosmeticUpdater() {}

    public static String status() {
        return status;
    }

    public static void installLatest() {
        if (!RUNNING.compareAndSet(false, true)) {
            status = "Update is already downloading...";
            return;
        }

        status = "Downloading latest version...";
        CompletableFuture.runAsync(() -> {
            Path temporary = null;
            try {
                ModContainer container = FabricLoader.getInstance().getModContainer("visualcosmetics")
                        .orElseThrow(() -> new IOException("Cannot locate installed mod"));
                Path installedJar = container.getOrigin().getPaths().stream()
                        .filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".jar"))
                        .findFirst()
                        .orElseThrow(() -> new IOException("Installed mod JAR was not found (development environment?)"));

                temporary = Files.createTempFile(installedJar.getParent(), "visualcosmetics-", ".download");
                HttpRequest request = HttpRequest.newBuilder(LATEST_JAR)
                        .timeout(Duration.ofMinutes(2))
                        .header("User-Agent", "VisualCosmetics-Updater")
                        .GET().build();
                HttpResponse<Path> response = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(20))
                        .followRedirects(HttpClient.Redirect.NORMAL)
                        .build()
                        .send(request, HttpResponse.BodyHandlers.ofFile(temporary));

                if (response.statusCode() != 200 || Files.size(temporary) < 1024) {
                    throw new IOException("GitHub did not return a valid mod JAR (HTTP " + response.statusCode() + ")");
                }

                // Replace the actual installed JAR so the next game launch uses the update.
                Files.move(temporary, installedJar, StandardCopyOption.REPLACE_EXISTING);
                temporary = null;
                status = "Update installed. Restart Minecraft to apply it.";
            } catch (Exception exception) {
                status = "Update failed: " + (exception.getMessage() == null
                        ? exception.getClass().getSimpleName() : exception.getMessage());
            } finally {
                if (temporary != null) {
                    try { Files.deleteIfExists(temporary); } catch (IOException ignored) {}
                }
                RUNNING.set(false);
            }
        });
    }
}
