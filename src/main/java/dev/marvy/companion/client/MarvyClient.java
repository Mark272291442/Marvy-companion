package dev.marvy.companion.client;

import dev.marvy.companion.MarvyMod;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.entity.EntityRenderers;
import net.minecraft.client.render.entity.AllayEntityRenderer;

public final class MarvyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(MarvyMod.MARVY, AllayEntityRenderer::new);
        MarvyMod.LOGGER.info("Marvy entity renderer registered.");
    }
}
