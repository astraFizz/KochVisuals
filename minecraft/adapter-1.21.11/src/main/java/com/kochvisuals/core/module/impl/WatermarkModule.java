package com.kochvisuals.core.module.impl;

import com.kochvisuals.client.config.KochVisualsConfig;
import com.kochvisuals.core.module.ClientModule;
import com.kochvisuals.core.module.ModuleCategory;

public final class WatermarkModule extends ClientModule {
    private boolean showVersion;

    public WatermarkModule() {
        super("watermark", ModuleCategory.HUD);
        this.showVersion = KochVisualsConfig.watermarkShowVersion();
    }

    public boolean showVersion() { return showVersion; }

    public void setShowVersion(boolean showVersion) {
        this.showVersion = showVersion;
    }
}
