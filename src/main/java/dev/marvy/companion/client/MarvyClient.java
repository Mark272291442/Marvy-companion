package dev.marvy.companion.client;

import dev.marvy.companion.MarvyMod;
import dev.marvy.companion.entity.MarvyEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.AllayEntityRenderer;
import net.minecraft.util.ActionResult;

public final class MarvyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(MarvyMod.MARVY, AllayEntityRenderer::new);

        // Right-clicking your own Marvy opens the local companion chat/config screen.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient() || !(entity instanceof MarvyEntity marvy)) {
                return ActionResult.PASS;
            }
            if (!marvy.isOwnedBy(player)) {
                return ActionResult.PASS;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            client.setScreen(new MarvyConfigScreen(client.currentScreen));
            return ActionResult.SUCCESS;
        });

        MarvyMod.LOGGER.info("Marvy entity renderer and owner interaction registered.");
    }
}
