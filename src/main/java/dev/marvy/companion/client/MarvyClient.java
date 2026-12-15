package dev.marvy.companion.client;

import dev.marvy.companion.MarvyMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.AllayEntityRenderer;

public final class MarvyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(MarvyMod.MARVY, AllayEntityRenderer::new);
        MarvyMod.LOGGER.info("Marvy entity renderer registered.");
    }
}
