package dev.marvy.companion.client;

import dev.marvy.companion.MarvyMod;
import dev.marvy.companion.entity.MarvyEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;

public final class MarvyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(MarvyMod.MARVY, MarvyEntityRenderer::new);

        // The owner UUID is currently persisted on the server but is not synchronized
        // to the client. Do not use isOwnedBy() here or every client interaction can
        // be rejected. Opening this local screen does not grant server-side control.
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

        MarvyMod.LOGGER.info("Marvy custom renderer and mobile-friendly entity interaction registered.");
    }
}
