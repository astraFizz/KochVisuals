package com.kochvisuals.client.gui;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.core.module.ClientModule;
import com.kochvisuals.core.module.ModuleCategory;
import com.kochvisuals.core.module.ModuleRegistry;
import com.kochvisuals.core.module.impl.WatermarkModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/**
 * Responsive Dark Glass ClickGUI.
 *
 * The layout uses a fixed navigation rail and two content columns so that
 * labels and controls do not collide when the game window is resized.
 */
public final class ClickGuiScreen extends Screen {
    private static final int BACKDROP = 0xA6000000;
    private static final int WINDOW = 0xF0141D2A;
    private static final int SURFACE = 0xFF1B2736;
    private static final int SURFACE_HOVER = 0xFF26384B;
    private static final int BORDER = 0xFF304156;
    private static final int BLUE = 0xFF398BFF;
    private static final int TEXT = 0xFFF3F6FB;
    private static final int MUTED = 0xFF9BAEC4;
    private static final Identifier UI_FONT = Identifier.withDefaultNamespace("uniform");

    private final ModuleRegistry modules;
    private ModuleCategory selectedCategory = ModuleCategory.HUD;
    private String selectedModuleId;
    private String inputStatus = "INPUT: waiting";

    public ClickGuiScreen(ModuleRegistry modules) {
        super(Component.literal("Koch Visuals"));
        this.modules = modules;
        selectFirstModule();
    }

    private Component uiText(String value) {
        return Component.literal(value).setStyle(
                Style.EMPTY.withFont(new FontDescription.Resource(UI_FONT)));
    }

    private void text(GuiGraphics g, String value, int x, int y, int color) {
        g.drawString(this.font, uiText(value), x, y, color, false);
    }

    private void centered(GuiGraphics g, String value, int x, int y, int color) {
        g.drawCenteredString(this.font, uiText(value), x, y, color);
    }

    private int windowWidth() { return Math.min(720, Math.max(520, this.width - 72)); }
    private int windowHeight() { return Math.min(440, Math.max(340, this.height - 72)); }
    private int left() { return (this.width - windowWidth()) / 2; }
    private int top() { return (this.height - windowHeight()) / 2; }
    private int navX() { return left() + 16; }
    private int navY() { return top() + 82; }
    private int navWidth() { return 142; }
    private int bodyX() { return navX() + navWidth() + 14; }
    private int bodyY() { return top() + 70; }
    private int bodyBottom() { return top() + windowHeight() - 42; }
    private int listWidth() { return Math.max(210, Math.min(270, (windowWidth() - 210) / 2)); }
    private int settingsX() { return bodyX() + listWidth() + 14; }
    private int settingsWidth() { return left() + windowWidth() - 18 - settingsX(); }

    private void selectFirstModule() {
        selectedModuleId = modules.all().stream()
                .filter(module -> module.category() == selectedCategory)
                .map(ClientModule::id)
                .findFirst().orElse(null);
    }

    private String categoryLabel(ModuleCategory category) {
        return switch (category) {
            case VISUALS -> "Visuals";
            case HUD -> "HUD";
            case WORLD -> "World";
            case PLAYER -> "Player";
            case COMBAT -> "Combat";
            case CLIENT -> "Client";
        };
    }

    private String moduleLabel(ClientModule module) {
        String id = module.id();
        if (id == null || id.isBlank()) return "Unknown module";
        String[] words = id.replace('_', ' ').replace('-', ' ').split(" ");
        StringBuilder label = new StringBuilder();
        for (String word : words) {
            if (word.isBlank()) continue;
            if (!label.isEmpty()) label.append(' ');
            label.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return label.toString();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, BACKDROP);

        int x = left();
        int y = top();
        int w = windowWidth();
        int h = windowHeight();

        // Main glass surface and subtle frame.
        g.fill(x, y, x + w, y + h, WINDOW);
        g.fill(x, y, x + w, y + 3, BLUE);
        g.fill(x, y + 3, x + 1, y + h, BORDER);
        g.fill(x + w - 1, y + 3, x + w, y + h, BORDER);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, BORDER);

        text(g, "KOCH", x + 22, y + 19, BLUE);
        text(g, "VISUALS", x + 65, y + 19, TEXT);
        text(g, "CLIENT MODIFICATION  /  1.21.11", x + 22, y + 41, MUTED);
        text(g, "RIGHT SHIFT  ·  CLOSE", x + w - 166, y + 25, MUTED);
        g.fill(x + 16, y + 61, x + w - 16, y + 62, BORDER);

        // Navigation rail.
        int nx = navX();
        int ny = navY();
        g.fill(nx, ny, nx + navWidth(), bodyBottom(), SURFACE);
        text(g, "NAVIGATION", nx + 12, ny + 12, MUTED);

        int categoryY = ny + 34;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean active = category == selectedCategory;
            boolean hovered = mouseX >= nx + 7 && mouseX <= nx + navWidth() - 7
                    && mouseY >= categoryY && mouseY <= categoryY + 34;
            if (active) {
                g.fill(nx + 7, categoryY, nx + navWidth() - 7, categoryY + 34, 0xFF174B83);
                g.fill(nx + 7, categoryY + 5, nx + 10, categoryY + 29, BLUE);
            } else if (hovered) {
                g.fill(nx + 7, categoryY, nx + navWidth() - 7, categoryY + 34, SURFACE_HOVER);
            }
            text(g, categoryLabel(category), nx + 19, categoryY + 12,
                    active ? TEXT : MUTED);
            categoryY += 39;
        }

        // Module list.
        int bx = bodyX();
        int by = bodyY();
        int bw = listWidth();
        int bottom = bodyBottom();
        g.fill(bx, by, bx + bw, bottom, SURFACE);
        text(g, categoryLabel(selectedCategory).toUpperCase(), bx + 14, by + 13, BLUE);
        text(g, "MODULES", bx + 14, by + 31, MUTED);

        int rowY = by + 54;
        boolean any = false;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            any = true;
            boolean active = module.id().equals(selectedModuleId);
            boolean hovered = mouseX >= bx + 8 && mouseX <= bx + bw - 8
                    && mouseY >= rowY && mouseY <= rowY + 42;
            if (active) {
                g.fill(bx + 8, rowY, bx + bw - 8, rowY + 42, 0xFF203D5B);
                g.fill(bx + 8, rowY + 7, bx + 10, rowY + 35, BLUE);
            } else if (hovered) {
                g.fill(bx + 8, rowY, bx + bw - 8, rowY + 42, SURFACE_HOVER);
            }
            text(g, moduleLabel(module), bx + 19, rowY + 8, TEXT);
            text(g, module.isEnabled() ? "ENABLED" : "DISABLED",
                    bx + 19, rowY + 25, module.isEnabled() ? BLUE : MUTED);
            int toggleX = bx + bw - 48;
            int toggleColor = module.isEnabled() ? BLUE : 0xFF536274;
            g.fill(toggleX, rowY + 14, toggleX + 27, rowY + 28, toggleColor);
            int knobX = module.isEnabled() ? toggleX + 15 : toggleX + 2;
            g.fill(knobX, rowY + 16, knobX + 10, rowY + 26, 0xFFFFFFFF);
            rowY += 49;
        }
        if (!any) {
            text(g, "Nothing here yet", bx + 15, by + 65, TEXT);
            text(g, "Approved modules will appear", bx + 15, by + 84, MUTED);
            text(g, "in this category.", bx + 15, by + 101, MUTED);
        }

        // Settings panel.
        int sx = settingsX();
        int sw = settingsWidth();
        g.fill(sx, by, sx + sw, bottom, SURFACE);
        text(g, "SETTINGS", sx + 15, by + 13, BLUE);
        g.fill(sx + 15, by + 36, sx + sw - 15, by + 37, BORDER);

        ClientModule selected = selectedModuleId == null
                ? null : modules.find(selectedModuleId).orElse(null);
        int sy = by + 54;
        if (selected == null || selected.category() != selectedCategory) {
            text(g, "Choose a module", sx + 15, sy, TEXT);
            text(g, "Select a module from the", sx + 15, sy + 22, MUTED);
            text(g, "list to see its options.", sx + 15, sy + 39, MUTED);
        } else {
            text(g, moduleLabel(selected), sx + 15, sy, TEXT);
            text(g, selected.isEnabled() ? "Module is active" : "Module is inactive",
                    sx + 15, sy + 19, selected.isEnabled() ? BLUE : MUTED);
            sy += 48;

            if (selected instanceof WatermarkModule watermark) {
                g.fill(sx + 12, sy, sx + sw - 12, sy + 38, SURFACE_HOVER);
                text(g, "Minecraft version", sx + 23, sy + 13, TEXT);
                text(g, watermark.showVersion() ? "ON" : "OFF",
                        sx + sw - 48, sy + 13, watermark.showVersion() ? BLUE : MUTED);
                sy += 54;
            }
        }

        text(g, "HUD OPACITY", sx + 15, bottom - 73, MUTED);
        int sliderX = sx + 15;
        int sliderY = bottom - 49;
        int sliderW = Math.max(90, sw - 70);
        g.fill(sliderX, sliderY, sliderX + sliderW, sliderY + 5, 0xFF43546A);
        int fill = Math.round(sliderW * KochVisualsConfig.hudOpacity());
        g.fill(sliderX, sliderY, sliderX + fill, sliderY + 5, BLUE);
        g.fill(sliderX + fill - 4, sliderY - 4, sliderX + fill + 4, sliderY + 9, TEXT);
        text(g, Math.round(KochVisualsConfig.hudOpacity() * 100) + "%",
                sliderX + sliderW + 10, sliderY - 3, MUTED);

        text(g, "LOCAL SETTINGS  ·  NO TELEMETRY", x + 22, y + h - 25, MUTED);
        text(g, inputStatus, x + w - 190, y + h - 25, MUTED);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        inputStatus = "INPUT: KEY " + event.key();
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        inputStatus = "INPUT: CLICK " + Math.round(click.x()) + "," + Math.round(click.y()) + " B" + click.button();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x();
        double my = click.y();

        // Category navigation.
        int nx = navX();
        int categoryY = navY() + 34;
        for (ModuleCategory category : ModuleCategory.values()) {
            if (mx >= nx + 7 && mx <= nx + navWidth() - 7
                    && my >= categoryY && my <= categoryY + 34) {
                selectedCategory = category;
                selectFirstModule();
                return true;
            }
            categoryY += 39;
        }

        // Module selection and enable switch.
        int bx = bodyX();
        int bw = listWidth();
        int rowY = bodyY() + 54;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            if (mx >= bx + 8 && mx <= bx + bw - 8 && my >= rowY && my <= rowY + 42) {
                selectedModuleId = module.id();
                module.setEnabled(!module.isEnabled());
                KochVisualsConfig.setModuleEnabled(module.id(), module.isEnabled());
                return true;
            }
            rowY += 49;
        }

        // Watermark option and HUD opacity slider.
        ClientModule selected = selectedModuleId == null
                ? null : modules.find(selectedModuleId).orElse(null);
        int sx = settingsX();
        int sw = settingsWidth();
        int sy = bodyY() + 54;
        if (selected != null && selected.category() == selectedCategory) {
            sy += 48;
            if (selected instanceof WatermarkModule watermark) {
                if (mx >= sx + 12 && mx <= sx + sw - 12 && my >= sy && my <= sy + 38) {
                    watermark.setShowVersion(!watermark.showVersion());
                    KochVisualsConfig.setWatermarkShowVersion(watermark.showVersion());
                    return true;
                }
            }
        }

        int sliderX = sx + 15;
        int sliderY = bodyBottom() - 49;
        int sliderW = Math.max(90, sw - 70);
        if (mx >= sliderX && mx <= sliderX + sliderW && my >= sliderY - 8 && my <= sliderY + 13) {
            float value = (float) ((mx - sliderX) / sliderW);
            KochVisualsConfig.setHudOpacity(Math.max(0.35f, Math.min(1.0f, value)));
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
