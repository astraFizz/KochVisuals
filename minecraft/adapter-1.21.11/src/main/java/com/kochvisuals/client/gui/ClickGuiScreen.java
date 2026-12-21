package com.kochvisuals.client.gui;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.core.module.ClientModule;
import com.kochvisuals.core.module.ModuleCategory;
import com.kochvisuals.core.module.ModuleRegistry;
import com.kochvisuals.core.module.impl.WatermarkModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Interactive Dark Glass ClickGUI for Koch Visuals. */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xF0101722;
    private static final int PANEL_INNER = 0xFF202B3A;
    private static final int ROW = 0xFF26384B;
    private static final int BLUE = 0xFF368BFF;
    private static final int TEXT = 0xFFF2F6FC;
    private static final int MUTED = 0xFF9CB3CC;
    private static final Identifier UI_FONT = Identifier.withDefaultNamespace("uniform");

    private final ModuleRegistry modules;
    private ModuleCategory selectedCategory = ModuleCategory.VISUALS;
    private String selectedModuleId;

    public ClickGuiScreen(ModuleRegistry modules) {
        super(Component.literal("Koch Visuals"));
        this.modules = modules;
        selectFirstModule();
    }

    private Component uiText(String text) {
        return Component.literal(text).setStyle(Style.EMPTY.withFont(new FontDescription.Resource(UI_FONT)));
    }

    private void drawUiString(GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.drawString(this.font, uiText(text), x, y, color, false);
    }

    private void drawCenteredUiString(GuiGraphics graphics, String text, int x, int y, int color) {
        graphics.drawCenteredString(this.font, uiText(text), x, y, color);
    }

    private int panelWidth() { return Math.min(720, this.width - 40); }
    private int panelHeight() { return Math.min(430, this.height - 40); }
    private int left() { return (this.width - panelWidth()) / 2; }
    private int top() { return (this.height - panelHeight()) / 2; }
    private int tabTop() { return top() + 68; }
    private int tabWidth() { return (panelWidth() - 44) / ModuleCategory.values().length; }
    private int contentTop() { return tabTop() + 48; }
    private int listRight() { return left() + 22 + (panelWidth() - 44) / 2; }

    private void selectFirstModule() {
        selectedModuleId = modules.all().stream()
                .filter(module -> module.category() == selectedCategory)
                .map(ClientModule::id)
                .findFirst().orElse(null);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        int left = left();
        int top = top();
        int width = panelWidth();
        int height = panelHeight();

        graphics.fill(left, top, left + width, top + height, PANEL);
        graphics.fill(left, top, left + width, top + 3, BLUE);
        drawUiString(graphics, "KOCH VISUALS", left + 22, top + 18, TEXT);
        drawUiString(graphics, "Dark Glass  |  Right Shift to close", left + 22, top + 36, MUTED);

        int tabWidth = tabWidth();
        for (int i = 0; i < ModuleCategory.values().length; i++) {
            ModuleCategory category = ModuleCategory.values()[i];
            int x = left + 22 + i * tabWidth;
            boolean hovered = mouseX >= x && mouseX <= x + tabWidth - 5
                    && mouseY >= tabTop() && mouseY <= tabTop() + 28;
            int color = category == selectedCategory ? 0xFF1765CC : (hovered ? 0xFF344A63 : PANEL_INNER);
            graphics.fill(x, tabTop(), x + tabWidth - 5, tabTop() + 28, color);
            drawCenteredUiString(graphics, category.name(), x + (tabWidth - 5) / 2, tabTop() + 10, TEXT);
        }

        int contentTop = contentTop();
        int contentBottom = top + height - 22;
        graphics.fill(left + 22, contentTop, left + width - 22, contentBottom, PANEL_INNER);
        drawUiString(graphics, selectedCategory.name(), left + 38, contentTop + 14, BLUE);

        int split = listRight();
        graphics.fill(split, contentTop + 8, split + 1, contentBottom - 8, 0xFF344457);

        int rowY = contentTop + 38;
        boolean found = false;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            found = true;
            boolean selected = module.id().equals(selectedModuleId);
            boolean hovered = mouseX >= left + 34 && mouseX <= split - 12
                    && mouseY >= rowY && mouseY <= rowY + 30;
            graphics.fill(left + 34, rowY, split - 12, rowY + 30,
                    selected ? 0xFF294B70 : (hovered ? 0xFF30445B : ROW));
            drawUiString(graphics, module.id().toUpperCase(), left + 46, rowY + 10, TEXT);
            String state = module.isEnabled() ? "ON" : "OFF";
            drawUiString(graphics, state, split - 52, rowY + 10, module.isEnabled() ? BLUE : MUTED);
            rowY += 36;
        }

        if (!found) {
            drawUiString(graphics, "No modules in this category yet.", left + 38, contentTop + 58, TEXT);
            drawUiString(graphics, "New approved visual modules will appear here.",
                    left + 38, contentTop + 78, MUTED);
        }

        renderSettings(graphics, split + 18, contentTop + 14, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void renderSettings(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
        drawUiString(graphics, "MODULE SETTINGS", x, y, BLUE);
        ClientModule selected = selectedModuleId == null ? null : modules.find(selectedModuleId).orElse(null);
        if (selected == null || selected.category() != selectedCategory) {
            drawUiString(graphics, "Select a module", x, y + 28, TEXT);
            drawUiString(graphics, "to view its settings.", x, y + 46, MUTED);
            return;
        }

        drawUiString(graphics, selected.id().toUpperCase(), x, y + 28, TEXT);
        drawUiString(graphics, selected.isEnabled() ? "Currently enabled" : "Currently disabled",
                x, y + 46, selected.isEnabled() ? BLUE : MUTED);

        int settingY = y + 82;
        if (selected instanceof WatermarkModule watermark) {
            graphics.fill(x, settingY - 5, x + 250, settingY + 22, ROW);
            drawUiString(graphics, "Show Minecraft version", x + 9, settingY + 4, TEXT);
            drawUiString(graphics, watermark.showVersion() ? "ON" : "OFF",
                    x + 205, settingY + 4, watermark.showVersion() ? BLUE : MUTED);
            settingY += 48;
        }

        drawUiString(graphics, "HUD background opacity", x, settingY, TEXT);
        int barX = x;
        int barY = settingY + 24;
        int barWidth = 220;
        graphics.fill(barX, barY, barX + barWidth, barY + 6, 0xFF43536A);
        int fillWidth = Math.round(barWidth * KochVisualsConfig.hudOpacity());
        graphics.fill(barX, barY, barX + fillWidth, barY + 6, BLUE);
        drawUiString(graphics, Math.round(KochVisualsConfig.hudOpacity() * 100) + "%",
                barX + barWidth + 10, barY - 4, MUTED);
        drawUiString(graphics, "Click the bar to change", x, barY + 15, MUTED);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        double mouseX = click.x();
        double mouseY = click.y();
        int tabWidth = tabWidth();
        if (mouseY >= tabTop() && mouseY <= tabTop() + 28) {
            for (int i = 0; i < ModuleCategory.values().length; i++) {
                int x = left() + 22 + i * tabWidth;
                if (mouseX >= x && mouseX <= x + tabWidth - 5) {
                    selectedCategory = ModuleCategory.values()[i];
                    selectFirstModule();
                    return true;
                }
            }
        }

        int split = listRight();
        int rowY = contentTop() + 38;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            if (mouseX >= left() + 34 && mouseX <= split - 12
                    && mouseY >= rowY && mouseY <= rowY + 30) {
                selectedModuleId = module.id();
                module.setEnabled(!module.isEnabled());
                KochVisualsConfig.setModuleEnabled(module.id(), module.isEnabled());
                return true;
            }
            rowY += 36;
        }

        ClientModule selected = selectedModuleId == null ? null : modules.find(selectedModuleId).orElse(null);
        if (selected != null && selected.category() == selectedCategory) {
            int settingsX = split + 18;
            int settingY = contentTop() + 14 + 82;
            if (selected instanceof WatermarkModule watermark) {
                if (mouseX >= settingsX && mouseX <= settingsX + 250
                        && mouseY >= settingY - 5 && mouseY <= settingY + 22) {
                    watermark.setShowVersion(!watermark.showVersion());
                    KochVisualsConfig.setWatermarkShowVersion(watermark.showVersion());
                    return true;
                }
                settingY += 48;
            }
            int barY = settingY + 24;
            if (mouseX >= settingsX && mouseX <= settingsX + 220
                    && mouseY >= barY - 5 && mouseY <= barY + 12) {
                float value = (float) ((mouseX - settingsX) / 220.0);
                KochVisualsConfig.setHudOpacity(Math.max(0.35f, Math.min(1.0f, value)));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
