package dev.mwuwuhxhs.visualcosmetics;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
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
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class ResourcePackUpdater {
    private static final URI VERSION_URL = URI.create(
            "https://github.com/mwuwuhxhs/Vanillatouch/releases/latest/download/latest.json");
    private static final URI ZIP_URL = URI.create(
            "https://github.com/mwuwuhxhs/Vanillatouch/releases/latest/download/vanillatouch.zip");
    private static final String PACK_FOLDER = "Vanilla Touch";
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static volatile String status = "Check resource pack updates";
    private static volatile String action = "Check pack updates";
    private static volatile String latestVersion = "";
    private static volatile boolean updateAvailable;

    private ResourcePackUpdater() {}

    public static String actionLabel() { return action; }
    public static String status() { return status; }

    public static void checkForUpdates() {
        if (!RUNNING.compareAndSet(false, true)) return;
        action = "Checking pack...";
        status = "Checking resource pack version on GitHub...";
        CompletableFuture.runAsync(() -> {
            try {
                String json = requestText(VERSION_URL);
                java.util.regex.Matcher matcher = java.util.regex.Pattern
                        .compile("\\\"version\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(json);
                if (!matcher.find()) throw new IOException("Resource pack version is missing");
                String version = matcher.group(1);
                latestVersion = version;
                String installed = installedVersion();
                updateAvailable = compareVersions(version, installed) > 0;
                status = updateAvailable ? "Resource pack update available: " + version
                        : "Resource pack is up to date (" + installed + ")";
                action = updateAvailable ? "Download pack update" : "Check pack again";
            } catch (Exception e) {
                status = "Pack check failed: " + message(e);
                action = "Retry pack check";
            } finally {
                RUNNING.set(false);
            }
        });
    }

    public static void installLatest() {
        if (!updateAvailable || !RUNNING.compareAndSet(false, true)) return;
        action = "Downloading pack...";
        status = "Downloading Vanilla Touch " + latestVersion + "...";
        CompletableFuture.runAsync(() -> {
            Path tempZip = null;
            Path staging = null;
            Path backup = null;
            try {
                Path gameDir = FabricLoader.getInstance().getGameDir();
                Path packsDir = gameDir.resolve("resourcepacks");
                Files.createDirectories(packsDir);
                tempZip = Files.createTempFile(packsDir, "vanillatouch-", ".zip");
                HttpRequest request = HttpRequest.newBuilder(ZIP_URL).timeout(Duration.ofMinutes(2))
                        .header("User-Agent", "VanillaTouch-Updater").GET().build();
                HttpResponse<Path> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
                        .followRedirects(HttpClient.Redirect.NORMAL).build()
                        .send(request, HttpResponse.BodyHandlers.ofFile(tempZip));
                if (response.statusCode() != 200 || Files.size(tempZip) < 100)
                    throw new IOException("Invalid ZIP download (HTTP " + response.statusCode() + ")");

                staging = Files.createTempDirectory(packsDir, "vanillatouch-new-");
                extractSafely(tempZip, staging);
                if (!Files.isRegularFile(staging.resolve("pack.mcmeta")))
                    throw new IOException("Downloaded pack is missing pack.mcmeta");

                Path target = packsDir.resolve(PACK_FOLDER);
                if (Files.exists(target)) {
                    backup = packsDir.resolve(PACK_FOLDER + ".old");
                    deleteTree(backup);
                    Files.move(target, backup, StandardCopyOption.REPLACE_EXISTING);
                }
                Files.move(staging, target, StandardCopyOption.REPLACE_EXISTING);
                staging = null;
                deleteTree(backup);
                backup = null;
                Files.writeString(target.resolve(".vanillatouch-version"), latestVersion);
                status = "Vanilla Touch " + latestVersion + " installed. Press F3+T to reload resources.";
                action = "Check pack again";
                updateAvailable = false;
            } catch (Exception e) {
                status = "Pack download failed: " + message(e);
                action = "Retry pack check";
                try {
                    Path target = FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(PACK_FOLDER);
                    if (backup != null && Files.exists(backup) && !Files.exists(target))
                        Files.move(backup, target, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {}
            } finally {
                deleteTree(tempZip);
                deleteTree(staging);
                if (backup != null) deleteTree(backup);
                RUNNING.set(false);
            }
        });
    }

    private static String installedVersion() throws IOException {
        Path marker = FabricLoader.getInstance().getGameDir().resolve("resourcepacks")
                .resolve(PACK_FOLDER).resolve(".vanillatouch-version");
        return Files.isRegularFile(marker) ? Files.readString(marker).trim() : "0.0.0";
    }

    private static String requestText(URI uri) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30))
                .header("User-Agent", "VanillaTouch-Updater").GET().build();
        HttpResponse<String> response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15))
                .followRedirects(HttpClient.Redirect.NORMAL).build()
                .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("GitHub HTTP " + response.statusCode());
        return response.body();
    }

    private static void extractSafely(Path zip, Path destination) throws IOException {
        try (InputStream input = Files.newInputStream(zip); ZipInputStream stream = new ZipInputStream(input)) {
            ZipEntry entry;
            while ((entry = stream.getNextEntry()) != null) {
                Path output = destination.resolve(entry.getName()).normalize();
                if (!output.startsWith(destination)) throw new IOException("Unsafe ZIP entry");
                if (entry.isDirectory()) Files.createDirectories(output);
                else {
                    Files.createDirectories(output.getParent());
                    Files.copy(stream, output, StandardCopyOption.REPLACE_EXISTING);
                }
                stream.closeEntry();
            }
        }
    }

    private static void deleteTree(Path path) {
        if (path == null || !Files.exists(path)) return;
        try (var walk = Files.walk(path)) {
            walk.sorted((a, b) -> b.compareTo(a)).forEach(item -> {
                try { Files.deleteIfExists(item); } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }

    private static int compareVersions(String a, String b) {
        String[] x = a.split("[.+-]");
        String[] y = b.split("[.+-]");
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
