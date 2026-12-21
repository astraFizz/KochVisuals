# Koch Visuals

Koch Visuals is a visual-focused Minecraft Java client with a separate Windows launcher.

## Target platforms

- Windows 10/11 x64 launcher
- Minecraft Java Edition 1.21.11 first, then 1.16.5
- Fabric Loader

## Repository layout

- `minecraft/` — Fabric client modules and version adapters
- `launcher/` — Windows desktop launcher
- `assets/` — project artwork and UI resources
- `docs/` — specifications, architecture decisions, and development notes

## Project status

The project is in its technical-foundation phase. Compatibility with Legacy Launcher 170.2 Stable, Fabric toolchains, and supported rendering stacks must be verified before implementation decisions are treated as final.

## Principles

- Visual and quality-of-life features; no cheat functionality.
- Keep Minecraft version-specific code isolated behind adapters.
- Store game profiles and client settings locally.
- Do not require paid infrastructure or enable paid services automatically.
- Do not collect or upload diagnostic logs automatically.

See [the requirements](docs/specification/requirements.md) and [architecture overview](docs/architecture/overview.md).
