# Development roadmap

## Phase 0 — Repository and compatibility baseline
- [x] Create initial repository documentation.
- [ ] Inspect and confirm the project owner-provided logo asset.
- [ ] Verify Legacy Launcher 170.2 Stable behavior on the owner's Windows machine.
- [ ] Resolve exact Fabric/Java/Gradle toolchain for Minecraft 1.21.11.
- [ ] Resolve exact Fabric/Java/Gradle toolchain for Minecraft 1.16.5.
- [ ] Decide launcher desktop framework based on Windows support, maintainability, and packaging.
- [ ] Record all compatibility findings.

## Phase 1 — Minecraft 1.21.11 skeleton
- [ ] Create reproducible Gradle/Fabric project.
- [ ] Add client entrypoint and metadata.
- [ ] Build development and distributable artifacts.
- [ ] Launch in a clean test instance.
- [ ] Add basic logging and configuration persistence.
- [ ] Add module registry and settings model.

## Phase 2 — Shared client foundation
- [ ] Localization (Russian/English).
- [ ] Theme and color model.
- [ ] Module lifecycle and categories.
- [ ] Profile/configuration system.
- [ ] Preset serialization.
- [ ] Performance instrumentation.

## Phase 3 — UI
- [ ] ClickGUI Dark Glass shell.
- [ ] Module rows/cards and name search.
- [ ] Expandable module settings.
- [ ] Theme editor and saved themes.
- [ ] HUD renderer and HUD editor.
- [ ] Koch Visuals main menu integration.

## Phase 4 — Visual modules
Implement and test each module independently against the approved requirements. Prioritize core rendering abstractions before shader-heavy effects.

## Phase 5 — Windows launcher
- [ ] Select and document desktop framework.
- [ ] Build Dark Glass launcher shell.
- [ ] Local account storage and password hashing.
- [ ] Version/profile management.
- [ ] Legacy Launcher discovery and launch adapter.
- [ ] Java/Fabric provisioning.
- [ ] Update manifest verification and artifact repair.
- [ ] Local logs, launch history, and statistics.
- [ ] Discord RPC, disabled by default.
- [ ] Windows installer.

## Phase 6 — Minecraft 1.16.5 adapter
- [ ] Resolve compatible toolchain.
- [ ] Implement version-specific adapter.
- [ ] Port shared modules where supported.
- [ ] Test rendering and performance independently.

## Phase 7 — Release qualification
- [ ] Clean installation tests on Windows 10 and 11.
- [ ] Profile isolation tests.
- [ ] Update integrity and recovery tests.
- [ ] Launcher/game process lifecycle tests.
- [ ] Crash/restart limit tests.
- [ ] Performance baseline.
- [ ] Sodium/Iris compatibility report (if supported).
- [ ] Final installer smoke test.

## Quality gates

A feature is not complete merely because it compiles. It must:
1. Build reproducibly.
2. Work in the intended Minecraft/Windows version.
3. Save and reload settings correctly.
4. Handle missing optional dependencies safely.
5. Pass a documented manual or automated test.
