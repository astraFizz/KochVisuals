package com.kochvisuals.client.hud;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.core.module.ModuleRegistry;
import com.kochvisuals.core.module.impl.WatermarkModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Locale;

public final class HudOverlay {
    private static final int TEXT = 0xFFF2F6FC;
    private static final int MUTED = 0xFFB4C4D5;
    private static final int ACCENT = 0xFF69B5FF;

    private HudOverlay() { }

    public static void register(ModuleRegistry modules) {
        HudElementRegistry.addLast(
                net.minecraft.resources.Identifier.fromNamespaceAndPath("kochvisuals", "main_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.options.hideGui) return;

                    boolean showWatermark = modules.find("watermark").map(module -> module.isEnabled()).orElse(false);
                    boolean showCoordinates = modules.find("coordinates").map(module -> module.isEnabled()).orElse(false);
                    if (!showWatermark && !showCoordinates) return;

                    String brand = showWatermark
                            ? (KochVisualsConfig.watermarkShowVersion() ? "KOCH VISUALS  /  1.21.11" : "KOCH VISUALS")
                            : "POSITION";
                    String coordinates = "";
                    if (showCoordinates) {
                        var player = client.player;
                        coordinates = String.format(Locale.ROOT, "X %.1f   Y %.1f   Z %.1f",
                                player.getX(), player.getY(), player.getZ());
                    }

                    drawIsland(graphics, client, brand, coordinates);
                }
        );
    }

    private static void drawIsland(GuiGraphics g, Minecraft client, String brand, String coordinates) {
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int opacity = Math.round(KochVisualsConfig.hudOpacity() * 255);
        float scale = KochVisualsConfig.hudScale();
        int baseHeight = 32;
        int pad = 14;
        int brandWidth = client.font.width(brand);
        int coordinateWidth = coordinates.isEmpty() ? 0 : client.font.width(coordinates);
        int dividerGap = coordinates.isEmpty() ? 0 : 17;
        int baseWidth = Math.max(130, pad * 2 + 9 + brandWidth + dividerGap + coordinateWidth);
        int width = Math.round(baseWidth * scale);
        int height = Math.round(baseHeight * scale);

        int x;
        int y;
        switch (KochVisualsConfig.hudPosition()) {
            case "TOP_LEFT" -> x = 12;
            case "TOP_RIGHT" -> x = screenWidth - width - 12;
            case "BOTTOM_CENTER" -> x = (screenWidth - width) / 2;
            default -> x = (screenWidth - width) / 2;
        }
        y = "BOTTOM_CENTER".equals(KochVisualsConfig.hudPosition())
                ? screenHeight - height - 14 : 10;
        x = Math.max(4, Math.min(screenWidth - width - 4, x));

        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1.0f);

        int base = (Math.round(opacity * .78f) << 24) | 0x07111D;
        int edge = (Math.round(opacity * .48f) << 24) | 0x8BA7C2;
        int glow = (Math.round(opacity * .12f) << 24) | 0x4C9DFF;

        rounded(g, -3, -3, baseWidth + 6, baseHeight + 6, 18, 0x26000000);
        rounded(g, 0, 0, baseWidth, baseHeight, 16, base);
        rounded(g, 1, 1, baseWidth - 2, 1, 1, glow);
        outline(g, 0, 0, baseWidth, baseHeight, edge);
        rounded(g, 11, 12, 7, 7, 4, ACCENT);
        rounded(g, 12, 13, 3, 3, 2, 0xFFFFFFFF);

        int textY = (baseHeight - client.font.lineHeight) / 2;
        int brandX = 25;
        g.drawString(client.font, brand, brandX, textY, TEXT, false);
        if (!coordinates.isEmpty()) {
            int dividerX = brandX + brandWidth + 10;
            rounded(g, dividerX, 8, 1, baseHeight - 16, 1, 0x668AA0B8);
            g.drawString(client.font, coordinates, dividerX + 10, textY, MUTED, false);
        }
        g.pose().popPose();
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 13, y, x + w - 13, y + 1, color);
        g.fill(x + 13, y + h - 1, x + w - 13, y + h, color);
        g.fill(x, y + 13, x + 1, y + h - 13, color);
        g.fill(x + w - 1, y + 13, x + w, y + h - 13, color);
    }

    private static void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) { g.fill(x, y, x + w, y + h, color); return; }
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int row = 0; row < r; row++) {
            int inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - (r - row - .5) * (r - row - .5))));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }
}
