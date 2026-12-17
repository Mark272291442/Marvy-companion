package dev.marvy.companion.client;

import dev.marvy.companion.config.MarvyConfig;

import java.util.function.Consumer;

/** Selects OpenCode as the advanced primary brain and BigMoe as local fallback. */
public final class MarvyBrainRouter {
    private MarvyBrainRouter() {}

    public static void chat(String message, Consumer<String> callback) {
        if (!MarvyConfig.isOpenCodeEnabled()) {
            MarvyBridgeClient.chat(message, callback);
            return;
        }

        OpenCodeBrainClient.chat(message, result -> {
            if (result != null && !result.isBlank()) {
                callback.accept(result);
                return;
            }

            // Preserve the existing same-device BigMoe path if OpenCode is offline.
            MarvyBridgeClient.chat(message, fallback -> {
                String reply = fallback == null || fallback.isBlank()
                        ? "Both OpenCode and BigMoe are unavailable. Check their runtime status."
                        : fallback + " [Local BigMoe fallback]";
                callback.accept(reply);
            });
        });
    }
}
