package com.kochvisuals.client;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.client.gui.ClickGuiScreen;
import com.kochvisuals.client.hud.HudOverlay;
import com.kochvisuals.core.module.ModuleRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entry point for Koch Visuals on Minecraft 1.21.11. */
public final class KochVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "kochvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final ModuleRegistry MODULES = new ModuleRegistry();
    private static KeyMapping clickGuiKey;
    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );

    @Override
    public void onInitializeClient() {
        KochVisualsConfig.load();
        MODULES.registerBuiltIns();
        HudOverlay.register(MODULES);

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.kochvisuals.clickgui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ClickGuiScreen(MODULES));
                } else if (client.screen instanceof ClickGuiScreen) {
                    client.setScreen(null);
                }
            }
        });

        String version = FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        LOGGER.info("Koch Visuals {} initialized. Registered {} modules.", version, MODULES.size());
    }
}
