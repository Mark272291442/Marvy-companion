package dev.marvy.companion.client;

import dev.marvy.companion.config.MarvyConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small, bounded HTTP client for the Cl0udly loopback bridge. Never handles provider credentials. */
public final class MarvyBridgeClient {
    private static final String BASE = "http://127.0.0.1:4297/marvy/v1";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Marvy-Cl0udly-Bridge");
        t.setDaemon(true);
        return t;
    });
    private static final Pattern TOKEN = Pattern.compile("\\\"token\\\"\\s*:\\s*\\\"([a-fA-F0-9]{64})\\\"");
    private static final Pattern ERROR = Pattern.compile("\\\"error\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"");
    private static final Pattern PROVIDER = Pattern.compile("\\\"provider_id\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");
    private static final Pattern MODEL = Pattern.compile("\\\"model_id\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");
    private static final Pattern SELECTED = Pattern.compile("\\\"model_selected\\\"\\s*:\\s*(true|false)");
    private static final Pattern READY = Pattern.compile("\\\"opencode_ready\\\"\\s*:\\s*(true|false)");

    private MarvyBridgeClient() {}

    public static boolean isPaired() {
        return !MarvyConfig.getBridgeToken().isBlank();
    }

    public static void pair(String code, Consumer<String> callback) {
        IO.execute(() -> {
            String result;
            if (code == null || !code.trim().matches("\\d{6}")) {
                result = "Enter the 6-digit code.";
            } else {
                try {
                    String body = "{\"code\":\"" + code.trim() + "\"}";
                    String response = request("POST", "/pair", null, body);
                    Matcher token = TOKEN.matcher(response);
                    if (!token.find()) result = "Pairing failed: " + error(response, "unexpected_response");
                    else {
                        MarvyConfig.setBridgeToken(token.group(1));
                        result = "Paired with Cl0udly.";
                    }
                } catch (Exception e) {
                    result = "Bridge connection failed: " + diagnostic(e);
                }
            }
            postResult(callback, result);
        });
    }

    public static void check(Consumer<String> callback) {
        IO.execute(() -> {
            String result;
            String token = MarvyConfig.getBridgeToken();
            if (token.isBlank()) result = "Not paired yet.";
            else try {
                String response = request("GET", "/status", token, null);
                boolean ready = Boolean.parseBoolean(group(READY, response, "false"));
                boolean selected = Boolean.parseBoolean(group(SELECTED, response, "false"));
                String provider = group(PROVIDER, response, "");
                String model = group(MODEL, response, "");
                result = ready
                    ? (selected ? "Connected · " + provider + " / " + model : "Connected · select a model in Cl0udly.")
                    : "Paired · OpenCode server is not running.";
            } catch (Exception e) {
                result = "Bridge check failed: " + diagnostic(e);
            }
            postResult(callback, result);
        });
    }

    public static void chat(String message, Consumer<String> callback) {
        final JsonObject context = gameContext();
        IO.execute(() -> {
            String result;
            String token = MarvyConfig.getBridgeToken();
            if (token.isBlank()) result = "Pair with Cl0udly first.";
            else try {
                JsonObject body = new JsonObject();
                body.addProperty("message", message == null ? "" : message.trim());
                body.add("context", context);
                String response = request("POST", "/chat", token, body.toString(), 55_000);
                result = JsonParser.parseString(response).getAsJsonObject().get("reply").getAsString();
            } catch (Exception e) {
                result = "Marvy couldn't reply: " + diagnostic(e);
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

    public static void disconnect(Consumer<String> callback) {
        IO.execute(() -> {
            String token = MarvyConfig.getBridgeToken();
            if (!token.isBlank()) {
                try { request("POST", "/revoke", token, "{}"); } catch (Exception ignored) { }
            }
            MarvyConfig.setBridgeToken("");
            postResult(callback, "Disconnected from Cl0udly.");
        });
    }

    private static String request(String method, String path, String bearer, String body) throws Exception {
        return request(method, path, bearer, body, 3_000);
    }

    private static String request(String method, String path, String bearer, String body, int readTimeoutMs) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(BASE + path).openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(2_000);
        connection.setReadTimeout(readTimeoutMs);
        connection.setUseCaches(false);
        connection.setRequestProperty("Accept", "application/json");
        if (bearer != null && !bearer.isBlank()) connection.setRequestProperty("Authorization", "Bearer " + bearer);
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
            String response = stream == null ? "" : new String(stream.readNBytes(8_192), StandardCharsets.UTF_8);
            if (code < 200 || code >= 300) throw new IllegalStateException(error(response, "HTTP " + code));
            return response;
        } finally {
            connection.disconnect();
        }
    }

    private static String error(String json, String fallback) {
        return group(ERROR, json, fallback);
    }

    private static String diagnostic(Exception e) {
        String message = e.getMessage();
        if (message == null || message.isBlank()) return e.getClass().getSimpleName();
        message = message.replaceAll("[\\r\\n\\t]", " ").trim();
        return (e instanceof IllegalStateException ? "" : e.getClass().getSimpleName() + ": ")
                + message.substring(0, Math.min(message.length(), 120));
    }

    private static String group(Pattern pattern, String value, String fallback) {
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? matcher.group(1) : fallback;
    }

    private static void postResult(Consumer<String> callback, String result) {
        MinecraftClient.getInstance().execute(() -> callback.accept(result));
    }
}
