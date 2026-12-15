package dev.marvy.companion.client;

import dev.marvy.companion.MarvyMod;
import dev.marvy.companion.entity.MarvyEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public final class MarvyClient implements ClientModInitializer {
    private static final String CHAT_PREFIX = "@marvy";

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(MarvyMod.MARVY, MarvyEntityRenderer::new);

        // Let the player talk to Marvy directly from Minecraft's normal chat.
        // Messages without the exact @Marvy prefix continue to the server unchanged.
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!isMarvyMessage(message)) {
                return true;
            }

            String prompt = message.substring(CHAT_PREFIX.length()).trim();
            if (prompt.startsWith(":")) {
                prompt = prompt.substring(1).trim();
            }

            final String question = prompt;
            MinecraftClient client = MinecraftClient.getInstance();
            client.execute(() -> {
                if (client.inGameHud == null || client.player == null) {
                    return;
                }

                client.inGameHud.getChatHud().addMessage(
                        Text.literal("You → Marvy: " + (question.isEmpty() ? "(no message)" : question))
                );

                if (question.isEmpty()) {
                    client.inGameHud.getChatHud().addMessage(
                            Text.literal("[Marvy] Type @Marvy followed by your message.")
                    );
                    return;
                }

                client.inGameHud.getChatHud().addMessage(Text.literal("[Marvy] Thinking…"));
                MarvyBridgeClient.chat(question, result -> {
                    if (client.inGameHud != null) {
                        String reply = result == null ? "I couldn't produce a reply." : result.trim();
                        reply = reply.replace('\n', ' ').replace('\r', ' ');
                        client.inGameHud.getChatHud().addMessage(Text.literal("[Marvy] " + reply));
                    }
                });
            });

            // Do not broadcast private AI prompts to multiplayer/server chat.
            return false;
        });

        // The owner UUID is persisted server-side but is not synchronized to the client.
        // Opening this local screen does not grant server-side control.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient() || !(entity instanceof MarvyEntity)) {
                return ActionResult.PASS;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.currentScreen == null) {
                client.setScreen(new MarvyConfigScreen(null));
            }
            return ActionResult.SUCCESS;
        });

        MarvyMod.LOGGER.info("Marvy chat prefix and mobile-friendly entity interaction registered.");
    }

    private static boolean isMarvyMessage(String message) {
        if (message == null || message.length() < CHAT_PREFIX.length()
                || !message.regionMatches(true, 0, CHAT_PREFIX, 0, CHAT_PREFIX.length())) {
            return false;
        }

        return message.length() == CHAT_PREFIX.length()
                || Character.isWhitespace(message.charAt(CHAT_PREFIX.length()))
                || message.charAt(CHAT_PREFIX.length()) == ':';
    }
}
