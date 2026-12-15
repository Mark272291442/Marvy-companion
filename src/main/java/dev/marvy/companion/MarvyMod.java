package dev.marvy.companion;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MarvyMod implements ModInitializer {
    public static final String MOD_ID = "marvy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Marvy Companion core initialized.");
    }
}
