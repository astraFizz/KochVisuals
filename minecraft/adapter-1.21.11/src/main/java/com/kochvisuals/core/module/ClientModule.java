package com.kochvisuals.core.module;

import java.util.Objects;

/** Minimal metadata and enabled state shared by client modules. */
public abstract class ClientModule {
    private final String id;
    private final ModuleCategory category;
    private boolean enabled;

    protected ClientModule(String id, ModuleCategory category) {
        this.id = Objects.requireNonNull(id, "id");
        this.category = Objects.requireNonNull(category, "category");
        if (id.isBlank()) throw new IllegalArgumentException("Module id cannot be blank");
    }

    public final String id() { return id; }
    public final ModuleCategory category() { return category; }
    public final boolean isEnabled() { return enabled; }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    protected void onEnable() { }
    protected void onDisable() { }
}
