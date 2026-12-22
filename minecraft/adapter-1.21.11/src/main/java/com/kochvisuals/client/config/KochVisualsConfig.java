package com.kochvisuals.client.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small local configuration store. No network access or telemetry. */
public final class KochVisualsConfig {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kochvisuals.properties");
    private static final String[] HUD_POSITIONS = {"TOP_CENTER", "TOP_LEFT", "TOP_RIGHT", "BOTTOM_CENTER"};

    private KochVisualsConfig() { }

    public static void load() {
        VALUES.clear();
        if (Files.exists(FILE)) {
            try (InputStream input = Files.newInputStream(FILE)) {
                VALUES.load(input);
            } catch (IOException exception) {
                System.err.println("[Koch Visuals] Could not read config: " + exception.getMessage());
            }
        }
    }

    public static boolean moduleEnabled(String id, boolean defaultValue) {
        return Boolean.parseBoolean(VALUES.getProperty("module." + id, Boolean.toString(defaultValue)));
    }

    public static void setModuleEnabled(String id, boolean enabled) {
        VALUES.setProperty("module." + id, Boolean.toString(enabled));
        save();
    }

    public static boolean watermarkShowVersion() {
        return Boolean.parseBoolean(VALUES.getProperty("watermark.showVersion", "true"));
    }

    public static void setWatermarkShowVersion(boolean enabled) {
        VALUES.setProperty("watermark.showVersion", Boolean.toString(enabled));
        save();
    }

    public static String hudPosition() {
        String value = VALUES.getProperty("hud.position", "TOP_CENTER");
        for (String position : HUD_POSITIONS) if (position.equals(value)) return value;
        return "TOP_CENTER";
    }

    public static String cycleHudPosition() {
        String current = hudPosition();
        int index = 0;
        for (int i = 0; i < HUD_POSITIONS.length; i++) if (HUD_POSITIONS[i].equals(current)) index = i;
        String next = HUD_POSITIONS[(index + 1) % HUD_POSITIONS.length];
        VALUES.setProperty("hud.position", next);
        save();
        return next;
    }

    public static float hudOpacity() {
        try {
            return Math.max(0.35f, Math.min(1.0f, Float.parseFloat(VALUES.getProperty("hud.opacity", "0.86"))));
        } catch (NumberFormatException ignored) {
            return 0.86f;
        }
    }

    public static void setHudOpacity(float opacity) {
        VALUES.setProperty("hud.opacity", Float.toString(Math.max(0.35f, Math.min(1.0f, opacity))));
        save();
    }

    public static float hudScale() {
        try {
            return Math.max(0.65f, Math.min(1.50f, Float.parseFloat(VALUES.getProperty("hud.scale", "1.0"))));
        } catch (NumberFormatException ignored) {
            return 1.0f;
        }
    }

    public static void setHudScale(float scale) {
        VALUES.setProperty("hud.scale", Float.toString(Math.max(0.65f, Math.min(1.50f, scale))));
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "Koch Visuals local settings");
            }
        } catch (IOException exception) {
            System.err.println("[Koch Visuals] Could not save config: " + exception.getMessage());
        }
    }
}
