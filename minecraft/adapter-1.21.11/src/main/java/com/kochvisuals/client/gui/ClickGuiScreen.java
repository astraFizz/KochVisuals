package com.kochvisuals.client.gui;

import com.kochvisuals.core.module.ClientModule;
import com.kochvisuals.core.module.ModuleCategory;
import com.kochvisuals.core.module.ModuleRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/**
 * Initial Dark Glass ClickGUI shell. Module controls will be added as their
 * implementations are introduced.
 */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xF0101722;
    private static final int PANEL_INNER = 0xFF202B3A;
    private static final int BLUE = 0xFF368BFF;
    private static final int TEXT = 0xFFF2F6FC;
    private static final Identifier UI_FONT = Identifier.withDefaultNamespace("uniform");

    private final ModuleRegistry modules;
    private ModuleCategory selectedCategory = ModuleCategory.VISUALS;

    public ClickGuiScreen(ModuleRegistry modules) {
        super(Component.literal("Koch Visuals"));
        this.modules = modules;
    }

    private Component uiText(String text) {
        return Component.literal(text).setStyle(Style.EMPTY.withFont(UI_FONT));
    }

    private void drawUiString(GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.drawString(this.font, uiText(text), x, y, color, false);
    }

    private void drawCenteredUiString(GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.drawCenteredString(this.font, uiText(text), x, y, color);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);

        int panelWidth = Math.min(720, this.width - 40);
        int panelHeight = Math.min(430, this.height - 40);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 3, BLUE);
        drawUiString(graphics, "KOCH VISUALS", left + 22, top + 18, TEXT);
        drawUiString(graphics, "Dark Glass  |  Right Shift to close", left + 22, top + 36, 0xFF9CB3CC);

        int tabTop = top + 68;
        int tabWidth = (panelWidth - 44) / ModuleCategory.values().length;
        for (int i = 0; i < ModuleCategory.values().length; i++) {
            ModuleCategory category = ModuleCategory.values()[i];
            int x = left + 22 + i * tabWidth;
            int color = category == selectedCategory ? 0xFF1765CC : PANEL_INNER;
            graphics.fill(x, tabTop, x + tabWidth - 5, tabTop + 28, color);
            drawCenteredUiString(graphics, category.name(), x + (tabWidth - 5) / 2, tabTop + 10, TEXT);
        }

        int contentTop = tabTop + 48;
        graphics.fill(left + 22, contentTop, left + panelWidth - 22, top + panelHeight - 22, PANEL_INNER);
        drawUiString(graphics, selectedCategory.name(), left + 38, contentTop + 16, BLUE);

        int rowY = contentTop + 42;
        boolean found = false;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            found = true;
            graphics.fill(left + 34, rowY, left + panelWidth - 34, rowY + 28, 0xFF26384B);
            drawUiString(graphics, module.id(), left + 46, rowY + 10, TEXT);
            drawUiString(graphics, module.isEnabled() ? "ON" : "OFF",
                    left + panelWidth - 72, rowY + 10, module.isEnabled() ? BLUE : 0xFF9AA7B5);
            rowY += 34;
        }
        if (!found) {
            drawUiString(graphics, "Module framework is ready.",
                    left + 38, contentTop + 58, TEXT);
            drawUiString(graphics, "Approved modules will appear here as they are implemented.",
                    left + 38, contentTop + 78, 0xFF9CB3CC);
        }

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
