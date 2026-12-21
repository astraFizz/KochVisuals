package com.kochvisuals.core.module;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Ordered registry for client modules. */
public final class ModuleRegistry {
    private final Map<String, ClientModule> modules = new LinkedHashMap<>();

    public void register(ClientModule module) {
        if (module == null) throw new IllegalArgumentException("Module cannot be null");
        ClientModule previous = modules.putIfAbsent(module.id(), module);
        if (previous != null) throw new IllegalStateException("Duplicate module id: " + module.id());
    }

    public Optional<ClientModule> find(String id) { return Optional.ofNullable(modules.get(id)); }
    public Collection<ClientModule> all() { return Collections.unmodifiableCollection(modules.values()); }
    public int size() { return modules.size(); }

    public void registerBuiltIns() {
        // Built-in modules will be registered after their specifications and tests are added.
    }
}
