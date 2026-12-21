# Architecture overview

This document records the proposed architecture. It is a design baseline, not a claim that every integration has already been validated.

## 1. Repository boundaries

- minecraft/: Fabric mod workspace.
- launcher/: Windows desktop launcher.
- assets/: approved artwork, fonts, and UI resources.
- docs/: requirements, decisions, test plans, and compatibility notes.

The Minecraft mod and launcher are separate applications with separate build pipelines.

## 2. Minecraft module layers

### Common core
- Module lifecycle and registry.
- Settings types, validation, serialization.
- Profile/configuration management.
- Localization.
- Event abstractions.
- Shared math and utility code.
- UI state and theme models.

### Client UI
- ClickGUI.
- HUD rendering and editor.
- Theme editor.
- Preset management.
- In-game menu integration.

### Rendering
- Render abstractions for 2D overlays and world effects.
- Particle simulation.
- Shader resource lifecycle.
- Blur and motion-blur experiments behind capability checks.
- Performance counters and limits.

### Version adapters
Each Minecraft version owns its version-specific entrypoint, mixins, game accessors, rendering hooks, and API bindings. Shared modules must not import version-specific Minecraft classes directly.

Initial adapters:
- adapter-1.21.11
- adapter-1.16.5

## 3. Launcher layers

- Presentation: Dark Glass screens and navigation.
- Application services: account, profile, version, settings, news, diagnostics.
- Process orchestration: Legacy Launcher discovery, profile preparation, game process lifecycle.
- Install/update: Java and Fabric setup, managed mod artifacts, integrity verification.
- Persistence: local account database, launcher settings, game profile metadata, launch history.

Keep launcher process management isolated from UI code. All external process execution must use validated executable paths and argument lists; avoid shell-string concatenation.

## 4. Managed game directory

Use a dedicated Koch Visuals directory, separate from the user's existing Legacy Launcher game data. Keep per-version profiles isolated. Never overwrite unrelated user files.

Before installing or repairing a file:
1. Resolve the file under the managed root.
2. Reject path traversal and unexpected absolute paths.
3. Verify expected size/hash from trusted metadata.
4. Write to a temporary file.
5. Atomically replace the target after verification where possible.

## 5. Launcher-to-game lifecycle

The launcher should track the exact process it starts and its child process tree where supported. Closing the launcher should request orderly shutdown of that game session and only terminate processes associated with that session. Never kill every process named java/javaw.

A crash-restart policy must have a small finite retry count, a delay, and user-visible diagnostics.

## 6. Legacy Launcher boundary

Treat Legacy Launcher as an external dependency. Build a small integration adapter with:
- Installation discovery.
- Version/build identification.
- Supported launch argument generation.
- Profile/game-directory preparation.
- Process start and process tracking.
- Structured error reporting.

Do not rely on undocumented internal APIs. Validate the contract against Legacy Launcher 170.2 Stable before committing to the integration.

## 7. Local account security

The local account is an application gate, not a trusted online identity provider. Use a modern password KDF with per-account salt and reasonable parameters. Do not implement reversible password storage. Store only what is needed for local login and profile ownership.

A local-only design cannot enforce one human/one account globally. It can only enforce a local policy within a given installation/data store.

## 8. Updates

Use a signed manifest with:
- Product/channel version.
- Artifact paths.
- SHA-256 hashes.
- File sizes.
- Minimum supported launcher version.
- Compatibility metadata.

The launcher verifies the signature before trusting manifest contents, then verifies each downloaded artifact. Signing keys must not be committed to this repository.

## 9. Rendering compatibility

Rendering hooks differ across Minecraft versions and may be affected by Sodium/Iris. Keep optional rendering integrations behind explicit compatibility layers and capability checks. Base functionality must fail gracefully if an optional renderer is unavailable.

## 10. Proposed build strategy

Prefer a multi-project Gradle build for Minecraft modules, with independent version-specific source sets/projects. Keep launcher build independent unless a shared, stable data-contract module is justified.

The exact Java, Gradle, Loom, mappings, and Fabric API versions must be selected from the official compatibility matrix at implementation time and pinned in version catalogs/build files.
