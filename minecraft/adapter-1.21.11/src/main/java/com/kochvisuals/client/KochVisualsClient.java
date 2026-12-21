package com.kochvisuals.client;

import com.kochvisuals.core.module.ModuleRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry point for Koch Visuals on Minecraft 1.21.11. */
public final class KochVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "kochvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final ModuleRegistry MODULES = new ModuleRegistry();

    @Override
    public void onInitializeClient() {
        MODULES.registerBuiltIns();
        String version = FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        LOGGER.info("Koch Visuals {} initialized. Registered {} modules.", version, MODULES.size());
    }
}
