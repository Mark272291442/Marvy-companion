package dev.marvy.companion.client;

import net.fabricmc.api.ClientModInitializer;
import dev.marvy.companion.MarvyMod;

public final class MarvyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MarvyMod.LOGGER.info("Marvy client initialized.");
    }
}
