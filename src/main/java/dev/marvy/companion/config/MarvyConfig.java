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
    private static String openCodePassword = "";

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

    public static synchronized boolean isOpenCodeEnabled() {
        load();
        return Boolean.parseBoolean(VALUES.getProperty("brain.opencode.enabled", "true"));
    }

    public static synchronized void setOpenCodeEnabled(boolean enabled) {
        load();
        VALUES.setProperty("brain.opencode.enabled", Boolean.toString(enabled));
        save();
    }

    public static synchronized String getOpenCodeBaseUrl() {
        load();
        return VALUES.getProperty("opencode.base_url", "http://127.0.0.1:4096").trim();
    }

    public static synchronized void setOpenCodeBaseUrl(String baseUrl) {
        load();
        String value = baseUrl == null ? "" : baseUrl.trim();
        if (!value.isBlank()) VALUES.setProperty("opencode.base_url", value);
        else VALUES.remove("opencode.base_url");
        save();
    }

    public static synchronized String getOpenCodeUsername() {
        load();
        return VALUES.getProperty("opencode.username", "opencode").trim();
    }

    public static synchronized void setOpenCodeUsername(String username) {
        load();
        String value = username == null ? "" : username.trim();
        VALUES.setProperty("opencode.username", value.isBlank() ? "opencode" : value);
        save();
    }

    /** Kept in memory only; the OpenCode server password is never written to marvy.properties. */
    public static synchronized String getOpenCodePassword() {
        return openCodePassword;
    }

    public static synchronized void setOpenCodePassword(String password) {
        openCodePassword = password == null ? "" : password;
    }

    public static synchronized String getOpenCodeSessionId() {
        load();
        return VALUES.getProperty("opencode.session_id", "").trim();
    }

    public static synchronized void setOpenCodeSessionId(String sessionId) {
        load();
        if (sessionId == null || sessionId.isBlank()) VALUES.remove("opencode.session_id");
        else VALUES.setProperty("opencode.session_id", sessionId.trim());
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
