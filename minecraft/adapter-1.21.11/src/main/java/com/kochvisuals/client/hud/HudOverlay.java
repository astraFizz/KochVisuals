package com.kochvisuals.client.hud;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.core.module.ModuleRegistry;
import com.kochvisuals.core.module.impl.WatermarkModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class HudOverlay {
    private static final Identifier FONT = Identifier.withDefaultNamespace("uniform");

    private HudOverlay() { }

    public static void register(ModuleRegistry modules) {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("kochvisuals", "main_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.options.hideGui) return;

                    graphics.pose().pushMatrix();
                    try {
                        int y = 8;
                        if (modules.find("watermark").map(module -> module.isEnabled()).orElse(false)) {
                            WatermarkModule watermark = (WatermarkModule) modules.find("watermark").orElseThrow();
                            String label = watermark.showVersion()
                                    ? "KOCH VISUALS  |  Minecraft 1.21.11"
                                    : "KOCH VISUALS";
                            y = drawPanelLine(graphics, client, label, y, 0xFF67A7FF);
                        }

                        if (modules.find("coordinates").map(module -> module.isEnabled()).orElse(false)) {
                            var player = client.player;
                            String coordinates = String.format(Locale.ROOT, "XYZ  %.1f  /  %.1f  /  %.1f",
                                    player.getX(), player.getY(), player.getZ());
                            drawPanelLine(graphics, client, coordinates, y, 0xFFF2F6FC);
                        }
                    } finally {
                        graphics.pose().popMatrix();
                    }
                }
        );
    }

    private static int drawPanelLine(net.minecraft.client.gui.GuiGraphics graphics,
                                     Minecraft client, String value, int y, int textColor) {
        Component text = Component.literal(value)
                .setStyle(Style.EMPTY.withFont(new FontDescription.Resource(FONT)));
        int width = client.font.width(text);
        int alpha = Math.round(KochVisualsConfig.hudOpacity() * 190.0f);
        graphics.fill(5, y - 3, width + 15, y + client.font.lineHeight + 3, (alpha << 24) | 0x0D1522);
        graphics.fill(5, y - 3, 7, y + client.font.lineHeight + 3, 0xFF368BFF);
        graphics.drawString(client.font, text, 11, y, textColor, true);
        return y + client.font.lineHeight + 7;
    }
}
