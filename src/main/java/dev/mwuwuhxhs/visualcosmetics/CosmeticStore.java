package dev.mwuwuhxhs.visualcosmetics;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class CosmeticStore {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("visualcosmetics.properties");

    private CosmeticStore() {}

    static void load() {
        if (!Files.isRegularFile(FILE)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            CosmeticSelection.cape = enumValue(properties.getProperty("cape"),
                    CosmeticSelection.Cape.class, CosmeticSelection.Cape.NONE);
            CosmeticSelection.wings = enumValue(properties.getProperty("wings"),
                    CosmeticSelection.Wings.class, CosmeticSelection.Wings.NONE);
            CosmeticSelection.headwear = enumValue(properties.getProperty("headwear"),
                    CosmeticSelection.Headwear.class, CosmeticSelection.Headwear.NONE);
            CosmeticSelection.mask = enumValue(properties.getProperty("mask"),
                    CosmeticSelection.Mask.class, CosmeticSelection.Mask.NONE);
            CosmeticSelection.jumpCircle = Boolean.parseBoolean(properties.getProperty("jumpCircle", "true"));
            CosmeticSelection.aura = Boolean.parseBoolean(properties.getProperty("aura", "false"));
            CosmeticSelection.jumpCircleColor = enumValue(properties.getProperty("jumpCircleColor"), CosmeticSelection.Color.class, CosmeticSelection.Color.CYAN);
            CosmeticSelection.auraColor = enumValue(properties.getProperty("auraColor"), CosmeticSelection.Color.class, CosmeticSelection.Color.CYAN);
            CosmeticSelection.hudTitleX = integerValue(properties.getProperty("hudTitleX"), 8);
            CosmeticSelection.hudTitleY = integerValue(properties.getProperty("hudTitleY"), 8);
            CosmeticSelection.hudCosmeticsX = integerValue(properties.getProperty("hudCosmeticsX"), 8);
            CosmeticSelection.hudCosmeticsY = integerValue(properties.getProperty("hudCosmeticsY"), 30);
        } catch (IOException exception) {
            System.err.println("[Visual Cosmetics] Could not load cosmetics: " + exception.getMessage());
        }
    }

    static void save() {
        Properties properties = new Properties();
        properties.setProperty("cape", CosmeticSelection.cape.name());
        properties.setProperty("wings", CosmeticSelection.wings.name());
        properties.setProperty("headwear", CosmeticSelection.headwear.name());
        properties.setProperty("mask", CosmeticSelection.mask.name());
        properties.setProperty("jumpCircle", Boolean.toString(CosmeticSelection.jumpCircle));
        properties.setProperty("aura", Boolean.toString(CosmeticSelection.aura));
        properties.setProperty("jumpCircleColor", CosmeticSelection.jumpCircleColor.name());
        properties.setProperty("auraColor", CosmeticSelection.auraColor.name());
        properties.setProperty("hudTitleX", Integer.toString(CosmeticSelection.hudTitleX));
        properties.setProperty("hudTitleY", Integer.toString(CosmeticSelection.hudTitleY));
        properties.setProperty("hudCosmeticsX", Integer.toString(CosmeticSelection.hudCosmeticsX));
        properties.setProperty("hudCosmeticsY", Integer.toString(CosmeticSelection.hudCosmeticsY));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "Visual Cosmetics selections");
            }
        } catch (IOException exception) {
            System.err.println("[Visual Cosmetics] Could not save cosmetics: " + exception.getMessage());
        }
    }

    private static int integerValue(String value, int fallback) {\n        try { return value == null ? fallback : Integer.parseInt(value); }\n        catch (NumberFormatException exception) { return fallback; }\n    }\n\n    private static <T extends Enum<T>> T enumValue(String value, Class<T> type, T fallback) {
        if (value == null) return fallback;
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            return fallback;
        }
    }
}
