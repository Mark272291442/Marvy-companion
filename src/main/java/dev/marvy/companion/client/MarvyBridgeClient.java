package dev.marvy.companion.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import dev.marvy.companion.config.MarvyConfig;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Direct client for BigMoeOnEdge's on-device OpenAI-compatible API. */
public final class MarvyBridgeClient {
    private static final String BASE = "http://127.0.0.1:8765/v1";
    private static final String MODEL = "local";
    // Kept on the single IO thread; bounded to the latest six exchanges.
    private static final JsonArray HISTORY = new JsonArray();
    private static final Path HISTORY_FILE = FabricLoader.getInstance().getConfigDir().resolve("marvy-conversation.json");
    private static boolean historyLoaded;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Marvy-BigMoe-Local");
        t.setDaemon(true);
        return t;
    });

    private MarvyBridgeClient() {}

    public static void check(Consumer<String> callback) {
        IO.execute(() -> {
            String result;
            try {
                JsonObject models = JsonParser.parseString(request("GET", "/models", null)).getAsJsonObject();
                JsonArray data = models.has("data") && models.get("data").isJsonArray()
                        ? models.getAsJsonArray("data") : new JsonArray();
                result = data.size() > 0
                        ? "BigMoe connected · " + data.get(0).getAsJsonObject().get("id").getAsString()
                        : "BigMoe server reached · no model listed. Check that a model is loaded.";
            } catch (Exception e) {
                result = "BigMoe unavailable: " + diagnostic(e);
            }
            postResult(callback, result);
        });
    }

    public static void clearConversation() {
        IO.execute(() -> {
            while (HISTORY.size() > 0) HISTORY.remove(HISTORY.size() - 1);
            historyLoaded = true;
            try {
                Files.deleteIfExists(HISTORY_FILE);
            } catch (Exception e) {
                // The in-memory conversation is still cleared if disk cleanup fails.
            }
        });
    }

    private static void loadHistory() {
        if (historyLoaded) return;
        historyLoaded = true;
        try {
            if (Files.exists(HISTORY_FILE)) {
                JsonArray saved = JsonParser.parseString(Files.readString(HISTORY_FILE, StandardCharsets.UTF_8))
                        .getAsJsonArray();
                for (int i = Math.max(0, saved.size() - 12); i < saved.size(); i++) {
                    JsonObject item = saved.get(i).getAsJsonObject();
                    String role = item.has("role") ? item.get("role").getAsString() : "";
                    if (("user".equals(role) || "assistant".equals(role)) && item.has("content")) {
                        HISTORY.add(item.deepCopy());
                    }
                }
            }
        } catch (Exception e) {
            while (HISTORY.size() > 0) HISTORY.remove(HISTORY.size() - 1);
        }
    }

    private static void saveHistory() {
        try {
            Files.createDirectories(HISTORY_FILE.getParent());
            Files.writeString(HISTORY_FILE, HISTORY.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            // Chat remains usable even when local persistence is unavailable.
        }
    }

    public static void chat(String message, Consumer<String> callback) {
        final JsonObject context = gameContext();
        IO.execute(() -> {
            String result;
            loadHistory();
            if (message == null || message.trim().isEmpty()) {
                result = "Type a message first.";
            } else try {
                JsonArray messages = new JsonArray();
                JsonObject system = new JsonObject();
                system.addProperty("role", "system");
                system.addProperty("content",
                        "You are Marvy, a friendly, adaptive Minecraft companion. " +
                        "Answer naturally and concisely. You may explain plans and give advice, " +
                        "but you cannot directly control the game or perform actions. " +
                        "Use this current Minecraft context when relevant: " + context);
                messages.add(system);
                for (int i = 0; i < HISTORY.size(); i++) {
                    messages.add(HISTORY.get(i).deepCopy());
                }

                JsonObject user = new JsonObject();
                user.addProperty("role", "user");
                user.addProperty("content", message.trim());
                messages.add(user);

                JsonObject body = new JsonObject();
                body.addProperty("model", MODEL);
                body.add("messages", messages);
                body.addProperty("stream", false);
                body.addProperty("max_tokens", 512);

                JsonObject response = JsonParser.parseString(
                        request("POST", "/chat/completions", body.toString())
                ).getAsJsonObject();
                JsonArray choices = response.getAsJsonArray("choices");
                if (choices == null || choices.isEmpty()) {
                    result = "BigMoe returned no answer. Check its server log.";
                } else {
                    JsonObject choice = choices.get(0).getAsJsonObject();
                    JsonObject answer = choice.getAsJsonObject("message");
                    result = answer == null || answer.get("content") == null
                            ? "BigMoe returned an empty reply."
                            : answer.get("content").getAsString();
                    if (!result.isBlank()) {
                        HISTORY.add(user.deepCopy());
                        JsonObject assistant = new JsonObject();
                        assistant.addProperty("role", "assistant");
                        assistant.addProperty("content", result);
                        HISTORY.add(assistant);
                        while (HISTORY.size() > 12) HISTORY.remove(0);
                        saveHistory();
                    }
                }
            } catch (Exception e) {
                result = "Marvy local AI error: " + diagnostic(e);
            }
            postResult(callback, result);
        });
    }

    private static JsonObject gameContext() {
        JsonObject context = new JsonObject();
        var client = MinecraftClient.getInstance();
        var player = client.player;
        if (player == null || client.world == null) {
            context.addProperty("in_world", false);
            return context;
        }
        context.addProperty("in_world", true);
        context.addProperty("dimension", client.world.getRegistryKey().getValue().toString());
        context.addProperty("x", player.getX());
        context.addProperty("y", player.getY());
        context.addProperty("z", player.getZ());
        context.addProperty("health", player.getHealth());
        context.addProperty("food", player.getHungerManager().getFoodLevel());
        context.addProperty("held_item", player.getMainHandStack().getName().getString());
        return context;
    }

    private static String request(String method, String path, String body) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(BASE + path).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(2_500);
        // Local streamed MoE models can take longer to prefill on a phone.
        connection.setReadTimeout(180_000);
        connection.setUseCaches(false);
        connection.setRequestProperty("Accept", "application/json");
        String apiKey = MarvyConfig.getApiKey();
        if (!apiKey.isBlank()) {
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
        }
        if (body != null) {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = connection.getOutputStream()) { out.write(bytes); }
        }
        try {
            int code = connection.getResponseCode();
            InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String response = stream == null ? "" : new String(stream.readNBytes(16_384), StandardCharsets.UTF_8);
            if (code < 200 || code >= 300) {
                String detail = response.isBlank() ? "HTTP " + code : response;
                throw new IllegalStateException(detail.substring(0, Math.min(detail.length(), 180)));
            }
            return response;
        } finally {
            connection.disconnect();
        }
    }

    private static String diagnostic(Exception e) {
        String message = e.getMessage();
        if (message == null || message.isBlank()) return e.getClass().getSimpleName();
        message = message.replaceAll("[\\r\\n\\t]", " ").trim();
        return (e instanceof IllegalStateException ? "" : e.getClass().getSimpleName() + ": ")
                + message.substring(0, Math.min(message.length(), 140));
    }

    private static void postResult(Consumer<String> callback, String result) {
        MinecraftClient.getInstance().execute(() -> callback.accept(result));
    }
}
