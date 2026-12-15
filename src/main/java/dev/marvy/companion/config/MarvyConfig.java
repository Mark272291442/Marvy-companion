package dev.marvy.companion.config;

import dev.marvy.companion.MarvyMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class MarvyConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("marvy.properties");
    private static final Properties VALUES = new Properties();
    private static boolean loaded;

    private MarvyConfig() {}

    public static synchronized void load() {
        if (loaded) return;
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                VALUES.load(in);
            } catch (IOException e) {
                MarvyMod.LOGGER.error("Could not load Marvy settings.", e);
            }
        }
        loaded = true;
    }

    public static synchronized boolean isAutonomyEnabled() {
        load();
        return Boolean.parseBoolean(VALUES.getProperty("autonomy.enabled", "false"));
    }

    public static synchronized void setAutonomyEnabled(boolean enabled) {
        load();
        VALUES.setProperty("autonomy.enabled", Boolean.toString(enabled));
        save();
    }

    public static synchronized String getApiKey() {
        load();
        return VALUES.getProperty("bigmoe.api_key", "");
    }

    public static synchronized void setApiKey(String apiKey) {
        load();
        VALUES.setProperty("bigmoe.api_key", apiKey == null ? "" : apiKey.trim());
        save();
    }

    public static synchronized String getPersonality() {
        load();
        return VALUES.getProperty("personality", "adaptive");
    }

    public static synchronized void setPersonality(String personality) {
        load();
        VALUES.setProperty("personality", personality);
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                VALUES.store(out, "Marvy Companion settings");
            }
        } catch (IOException e) {
            MarvyMod.LOGGER.error("Could not save Marvy settings.", e);
        }
    }
}
