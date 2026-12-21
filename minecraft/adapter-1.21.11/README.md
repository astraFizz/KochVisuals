# Koch Visuals — Minecraft 1.21.11

First Fabric adapter and initial game development target.

## Pinned toolchain baseline
- Minecraft 1.21.11
- Java 21
- Fabric Loom 1.14
- Gradle 9.2
- Fabric Loader 0.18.4
- Fabric API 0.141.7+1.21.11
- Official Mojang mappings

## Build
Run from this directory with Gradle 9.2 installed:

```powershell
gradle --no-daemon clean build
```

The remapped distributable JAR is produced under `build/libs/`.

## Run the development client
```powershell
gradle runClient
```

The first run downloads Minecraft development dependencies and assets. Use a test profile, never a personal game directory.

## Current implementation
- Fabric client entrypoint.
- Initial module category enum.
- Base module lifecycle model.
- Ordered module registry.

No visual modules or ClickGUI are implemented yet.
