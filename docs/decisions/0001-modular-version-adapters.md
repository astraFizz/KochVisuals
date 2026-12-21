# ADR 0001 — Shared core with version-specific adapters

- **Status:** Proposed baseline
- **Date:** 2026-12-21

## Context

Koch Visuals targets Minecraft 1.21.11 first and 1.16.5 second. Game APIs, rendering paths, mappings, and mixin targets differ between these versions.

## Decision

Use a shared, game-API-independent core plus separate version-specific adapters. Keep entrypoints, mixins, game access, and render integration version-specific.

## Consequences

- Shared settings, module metadata, profile formats, and reusable algorithms can be maintained once.
- Version-specific rendering and game hooks remain isolated.
- Each adapter must compile and test independently.
- Avoid sharing Minecraft classes across the common module.
- Some modules may need different implementations or documented limitations between versions.

## Revisit when

The chosen Gradle/Fabric project structure or official toolchain constraints show that a different multi-project layout is more maintainable.
