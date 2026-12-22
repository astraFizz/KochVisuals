package com.kochvisuals.client.gui;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.core.module.ClientModule;
import com.kochvisuals.core.module.ModuleCategory;
import com.kochvisuals.core.module.ModuleRegistry;
import com.kochvisuals.core.module.impl.WatermarkModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Compact Liquid Glass-style ClickGUI. */
public final class ClickGuiScreen extends Screen {
    private static final int GLASS = 0xD9162231;
    private static final int GLASS_LIGHT = 0xB82B3B50;
    private static final int GLASS_HOVER = 0xC83A526B;
    private static final int BORDER = 0x665F7894;
    private static final int BLUE = 0xFF63A9FF;
    private static final int TEXT = 0xFFF2F6FC;
    private static final int MUTED = 0xFF9BAFC4;

    private final ModuleRegistry modules;
    private ModuleCategory selectedCategory = ModuleCategory.HUD;
    private String selectedModuleId;

    public ClickGuiScreen(ModuleRegistry modules) {
        super(Component.literal("Koch Visuals"));
        this.modules = modules;
        selectFirstModule();
    }

    // Smaller floating window: roughly 15% less width and height than the previous layout.
    private int windowWidth() { return Math.min(650, Math.max(320, this.width - 48)); }
    private int windowHeight() { return Math.min(400, Math.max(300, this.height - 48)); }
    private int left() { return (this.width - windowWidth()) / 2; }
    private int top() { return (this.height - windowHeight()) / 2; }
    private int navY() { return top() + 62; }
    private int navHeight() { return 38; }
    private int bodyY() { return top() + 116; }
    private int bodyBottom() { return top() + windowHeight() - 24; }
    private int listX() { return left() + 18; }
    private int listWidth() { return Math.max(125, Math.min(260, (windowWidth() - 56) / 2)); }
    private int settingsX() { return listX() + listWidth() + 12; }
    private int settingsWidth() { return left() + windowWidth() - 18 - settingsX(); }

    private void rounded(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) { g.fill(x, y, x + w, y + h, color); return; }
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int row = 0; row < r; row++) {
            int inset = (int) Math.ceil(r - Math.sqrt(Math.max(0, r * r - (r - row - .5) * (r - row - .5))));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
    }

    private void text(GuiGraphics g, String value, int x, int y, int color) {
        g.drawString(this.font, Component.literal(value), x, y, color, false);
    }

    private void selectFirstModule() {
        selectedModuleId = modules.all().stream()
                .filter(module -> module.category() == selectedCategory)
                .map(ClientModule::id).findFirst().orElse(null);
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
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Do not call blurBeforeThisStratum here. Screen rendering can invoke this
        // background hook more than once in a frame; Minecraft's blur API permits
        // only one invocation per frame and otherwise crashes with IllegalStateException.
        if (this.minecraft != null && this.minecraft.level != null) {
            g.fill(0, 0, this.width, this.height, 0x52040A12);
        } else {
            super.renderBackground(g, mouseX, mouseY, delta);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        int x = left(), y = top(), w = windowWidth(), h = windowHeight();

        rounded(g, x - 5, y - 4, w + 10, h + 8, 18, 0x33000000);
        rounded(g, x, y, w, h, 16, GLASS);
        rounded(g, x + 1, y + 1, w - 2, 1, 1, 0x55FFFFFF);
        rounded(g, x + 1, y + 1, w - 2, h - 2, 15, BORDER);
        rounded(g, x + 18, y + 51, w - 36, 1, 1, 0x557A9BB8);

        text(g, "KOCH", x + 20, y + 17, BLUE);
        text(g, "VISUALS", x + 61, y + 17, TEXT);
        text(g, "LIQUID GLASS  /  CLIENT", x + 20, y + 34, MUTED);
        text(g, "RIGHT SHIFT  ·  CLOSE", x + w - 154, y + 22, MUTED);

        int tabGap = 7;
        int tabWidth = Math.max(42, (w - 40 - tabGap * 5) / 6);
        int tabX = x + 20;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean active = category == selectedCategory;
            rounded(g, tabX, navY(), tabWidth, navHeight(), 12,
                    active ? 0xD52C5E91 : GLASS_LIGHT);
            if (active) {
                rounded(g, tabX + 10, navY() + navHeight() - 4, tabWidth - 20, 2, 1, BLUE);
                rounded(g, tabX + 1, navY() + 1, tabWidth - 2, 1, 1, 0x66FFFFFF);
            } else if (mouseX >= tabX && mouseX <= tabX + tabWidth
                    && mouseY >= navY() && mouseY <= navY() + navHeight()) {
                rounded(g, tabX, navY(), tabWidth, navHeight(), 12, GLASS_HOVER);
            }
            int labelWidth = this.font.width(categoryLabel(category));
            text(g, categoryLabel(category), tabX + (tabWidth - labelWidth) / 2,
                    navY() + 14, active ? TEXT : MUTED);
            tabX += tabWidth + tabGap;
        }

        int bx = listX(), by = bodyY(), bw = listWidth(), bottom = bodyBottom();
        rounded(g, bx, by, bw, bottom - by, 12, GLASS_LIGHT);
        rounded(g, settingsX(), by, settingsWidth(), bottom - by, 12, GLASS_LIGHT);
        text(g, categoryLabel(selectedCategory).toUpperCase(), bx + 14, by + 15, BLUE);
        text(g, "MODULES", bx + 14, by + 31, MUTED);

        int rowY = by + 48;
        boolean any = false;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            any = true;
            boolean active = module.id().equals(selectedModuleId);
            boolean hovered = mouseX >= bx + 8 && mouseX <= bx + bw - 8
                    && mouseY >= rowY && mouseY <= rowY + 40;
            if (active) rounded(g, bx + 7, rowY, bw - 14, 40, 9, 0xB52E5278);
            else if (hovered) rounded(g, bx + 7, rowY, bw - 14, 40, 9, GLASS_HOVER);
            text(g, moduleLabel(module), bx + 16, rowY + 9, TEXT);
            text(g, module.isEnabled() ? "ON" : "OFF", bx + 16, rowY + 25,
                    module.isEnabled() ? BLUE : MUTED);
            int toggleX = bx + bw - 47;
            rounded(g, toggleX, rowY + 13, 30, 14, 7,
                    module.isEnabled() ? 0xFF397FC4 : 0xFF536274);
            rounded(g, toggleX + (module.isEnabled() ? 17 : 3), rowY + 15, 10, 10, 5, 0xFFFFFFFF);
            rowY += 47;
        }
        if (!any) {
            text(g, "Nothing here yet", bx + 14, by + 67, TEXT);
            text(g, "Modules will appear here", bx + 14, by + 85, MUTED);
            text(g, "when they are implemented.", bx + 14, by + 101, MUTED);
        }

        int sx = settingsX(), sw = settingsWidth();
        text(g, "CUSTOMIZE", sx + 15, by + 16, BLUE);
        text(g, "Selected module", sx + 15, by + 39, MUTED);
        ClientModule selected = selectedModuleId == null ? null : modules.find(selectedModuleId).orElse(null);
        text(g, selected == null ? "No module selected" : moduleLabel(selected), sx + 15, by + 58, TEXT);
        if (selected != null) {
            text(g, selected.isEnabled() ? "Currently enabled" : "Currently disabled",
                    sx + 15, by + 76, selected.isEnabled() ? BLUE : MUTED);
        }

        if (selectedCategory == ModuleCategory.HUD) {
            int oy = by + 112;
            text(g, "DYNAMIC ISLAND", sx + 15, oy, BLUE);
            rounded(g, sx + 12, oy + 12, sw - 24, 34, 9, GLASS_HOVER);
            text(g, "Show Minecraft version", sx + 22, oy + 24, TEXT);
            text(g, KochVisualsConfig.watermarkShowVersion() ? "ON" : "OFF",
                    sx + sw - 48, oy + 24, BLUE);
            rounded(g, sx + 12, oy + 54, sw - 24, 34, 9, GLASS_HOVER);
            text(g, "Island position", sx + 22, oy + 66, TEXT);
            text(g, positionLabel(KochVisualsConfig.hudPosition()),
                    sx + Math.max(100, sw - 118), oy + 66, BLUE);
            text(g, "ISLAND SIZE", sx + 15, bottom - 103, MUTED);
            int sizeX = sx + 15, sizeY = bottom - 82, sizeW = Math.max(70, sw - 82);
            rounded(g, sizeX, sizeY, sizeW, 4, 2, 0xFF52657A);
            int sizeFill = Math.round(sizeW * (KochVisualsConfig.hudScale() - 0.65f) / 0.85f);
            rounded(g, sizeX, sizeY, Math.max(2, sizeFill), 4, 2, BLUE);
            rounded(g, sizeX + sizeFill - 4, sizeY - 4, 8, 12, 4, TEXT);
            text(g, Math.round(KochVisualsConfig.hudScale() * 100) + "%",
                    sizeX + sizeW + 9, sizeY - 4, MUTED);

            text(g, "HUD OPACITY", sx + 15, bottom - 51, MUTED);
            int sliderX = sx + 15, sliderY = bottom - 29, sliderW = Math.max(70, sw - 82);
            rounded(g, sliderX, sliderY, sliderW, 4, 2, 0xFF52657A);
            int fill = Math.round(sliderW * (KochVisualsConfig.hudOpacity() - 0.35f) / 0.65f);
            rounded(g, sliderX, sliderY, Math.max(2, fill), 4, 2, BLUE);
            rounded(g, sliderX + fill - 4, sliderY - 4, 8, 12, 4, TEXT);
            text(g, Math.round(KochVisualsConfig.hudOpacity() * 100) + "%",
                    sliderX + sliderW + 9, sliderY - 4, MUTED);
        } else {
            text(g, "Module settings", sx + 15, by + 112, BLUE);
            text(g, "Options will appear here", sx + 15, by + 136, MUTED);
        }

        text(g, "LOCAL CONFIG  ·  NO TELEMETRY", x + 20, y + h - 15, MUTED);
        super.render(g, mouseX, mouseY, delta);
    }

    private String positionLabel(String value) {
        return switch (value) {
            case "TOP_LEFT" -> "Top left";
            case "TOP_RIGHT" -> "Top right";
            case "BOTTOM_CENTER" -> "Bottom";
            default -> "Top center";
        };
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mx = click.x(), my = click.y();
        int x = left(), w = windowWidth();
        int tabGap = 7;
        int tabWidth = Math.max(42, (w - 40 - tabGap * 5) / 6);
        int tabX = x + 20;
        for (ModuleCategory category : ModuleCategory.values()) {
            if (mx >= tabX && mx <= tabX + tabWidth && my >= navY() && my <= navY() + navHeight()) {
                selectedCategory = category;
                selectFirstModule();
                return true;
            }
            tabX += tabWidth + tabGap;
        }

        int bx = listX(), bw = listWidth(), rowY = bodyY() + 48;
        for (ClientModule module : modules.all()) {
            if (module.category() != selectedCategory) continue;
            if (mx >= bx + 7 && mx <= bx + bw - 7 && my >= rowY && my <= rowY + 40) {
                selectedModuleId = module.id();
                module.setEnabled(!module.isEnabled());
                KochVisualsConfig.setModuleEnabled(module.id(), module.isEnabled());
                return true;
            }
            rowY += 47;
        }

        if (selectedCategory == ModuleCategory.HUD) {
            int sx = settingsX(), sw = settingsWidth(), oy = bodyY() + 112, bottom = bodyBottom();
            ClientModule selected = selectedModuleId == null ? null : modules.find(selectedModuleId).orElse(null);
            if (selected instanceof WatermarkModule watermark
                    && mx >= sx + 12 && mx <= sx + sw - 12 && my >= oy + 12 && my <= oy + 46) {
                watermark.setShowVersion(!watermark.showVersion());
                KochVisualsConfig.setWatermarkShowVersion(watermark.showVersion());
                return true;
            }
            if (mx >= sx + 12 && mx <= sx + sw - 12 && my >= oy + 54 && my <= oy + 88) {
                KochVisualsConfig.cycleHudPosition();
                return true;
            }
            int sizeX = sx + 15, sizeY = bottom - 82, sizeW = Math.max(70, sw - 82);
            if (mx >= sizeX && mx <= sizeX + sizeW && my >= sizeY - 8 && my <= sizeY + 13) {
                KochVisualsConfig.setHudScale(0.65f + (float) ((mx - sizeX) / sizeW) * 0.85f);
                return true;
            }
            int sliderX = sx + 15, sliderY = bottom - 29, sliderW = Math.max(70, sw - 82);
            if (mx >= sliderX && mx <= sliderX + sliderW && my >= sliderY - 8 && my <= sliderY + 13) {
                KochVisualsConfig.setHudOpacity(0.35f + (float) ((mx - sliderX) / sliderW) * 0.65f);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT || event.key() == GLFW.GLFW_KEY_ESCAPE) {
            this.minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
